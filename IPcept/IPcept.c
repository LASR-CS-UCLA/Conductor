/*
 * IPcept module
 *
 * Author:   Mark Yarvis
 * Date:     June 27, 1998
 * Version:  1.0
 *
 * The IPcept module enables transparent interception of local TCP 
 * connections.  This functionality is very similar to the transparent
 * proxy facility in the firewall, but IPcept allows transparent 
 * interception of local sockets.
 *
 * IPcept implements a set of protocol operations that
 *	(1) allows a bound socket to specify that it will proxy for a 
 *          particular port (through a new socket option).
 *      (2) transparently changes the destination address of a socket
 *	    if the original destination has been proxied.
 *	(3) allows an accepting socket to determine the original destination
 *	    of the client.
 *	(4) allows a connecting socket to masquerade as a different source by
 *	    changing its source address.
 *	(5) reports appropriate addresses for getsockname() and getpeername()
 *
 * These protocol operations are stacked on top of the normal TCP operations.
 * A call to each IPcept protocol operation typically calls the same TCP 
 * operation.
 *
 * Support for protocol stacking is required in the kernel in the form of 
 * the sock_replace() call.  The IPcept module replaces the normal IP
 * proto_ops structure with the IPcept proto_ops structure.  So, each new 
 * IP socket receives the IPcept operation structure.  As soon as it can
 * be determined that the socket will not proxy, be proxied, masquerade, 
 * or be masqueraded, the socket's operations are replaced with the IP 
 * proto_ops, removing IPcept from the picture.
 *
 * Once it is determined that a socket will definately require IPcept 
 * support (for proxying or masquerading), a structure will be created, 
 * allowing IPcept to track the type of support requested.  These structures
 * are kept in a single linked list (this could be changed, in the future,
 * for performance) and accessed using the lookup*() functions.
 *
 * This module can not be unloaded while there exists a socket that is still
 * using the IPcept operations.  In particular, any bound socket (even one
 * not proxying) that was created after loading IPcept will continue to 
 * use the IPcept operations, because of the possibility that, during an
 * accept(), the client will be masquerading.
 */

#define MODULE
#define __KERNEL__

#define DEBUG 1

#include <linux/module.h>

#include <linux/socket.h>
#include <linux/net.h>
#include <linux/in.h>
#include <net/sock.h>
#include <asm/segment.h>
#include <asm/system.h>
#include <linux/proc_fs.h>

#include "IPcept.h"

/* The protocol ops structure for IP that we replaced. */
static struct proto_ops *ipops;

/*
 * The list of sockets we manage (usually this only includes the ones that
 * have special attributes). 
 */
static struct cept *cept_socks;

/***********************************************************************
 **                   Manage data structures                          **
 ***********************************************************************/

/*
 * Delete the struct cept associated with the given socket.
 * Returns 1 if object deleted, 0 if object not found.
 */
static int del_cept_socket(struct socket *sock) {
   struct cept *cs;

   /* If there are no elements, return */
   if (cept_socks==NULL) {
      return 0;
   }

   /* If it's the first element, remove it and return */
   if (cept_socks->sock == sock) {
      cs = cept_socks;
      cept_socks = cept_socks->next;
      kfree(cs);
      return 1;
   }

   /* Handle anything after the first element */
   for (cs = cept_socks; cs->next!=NULL; cs = cs->next) {
      if (cs->next->sock == sock) {
         struct cept *temp;
         temp = cs->next;
         cs->next = cs->next->next;
         kfree(temp);
         return 1;
      }
   }

   return 0;
}

/* 
 * Add a new struct cept, associated with the given sock, to the cept_socks 
 * list.
 */
static struct cept *add_socket(struct socket *sock) {
   struct cept *cs = (struct cept *) kmalloc(sizeof(struct cept), GFP_KERNEL);

   cs->flags = 0;
   cs->sock = sock;
   cs->sk = (struct sock *) sock->data;
   cs->num_ports = 0;

   cs->next = cept_socks;
   cept_socks = cs;

   return cs;
}

/*
 * Returns a cept struct that is proxying for a given port (if there is 
 * one), and NULL if there isn't.
 */
static struct cept * lookup_proxy(unsigned short redir) {
   struct cept *cs;

   for (cs = cept_socks; cs!=NULL; cs = cs->next) {
      if (IS_PROXY(cs)) {
         int i;
         for (i=0; i<cs->num_ports; i++) {
            if (cs->redir_port[i] == redir) {
               return cs;
            }
         }
      }
   }
   return NULL;
}

/*
 * Returns the cept struct that is pointing to the supplied socket (if 
 * there is one), and NULL if there isn't.
 */
static struct cept * lookup_socket(struct socket *sock) {
   struct cept *cs;

   for (cs = cept_socks; cs!=NULL; cs = cs->next) {
      if (cs->sock == sock) {
         return cs;
      }
   }
   return NULL;
}

/*
 * Returns the cept struct that is pointing to the socket with the
 * specified address and port number (if there is one), and NULL if 
 * there isn't.  Arguments are given in host byte order.
 */
static struct cept * lookup_address(long addr, unsigned short port) {
   struct cept *cs;

   for (cs = cept_socks; cs!=NULL; cs = cs->next) {
      if ((ntohl(cs->sk->saddr) == addr) && (cs->sk->num == port)) {
         return cs;
      }
   }
   return NULL;
}

/*
 * Free up memory set asside for managed sockets.  (Although, by the time
 * this is called, there shouldn't be any.)
 */
static void cleanup_cept_socks() {
   struct cept *cs;
   struct cept *temp;

   cs = cept_socks;
   while (cs!=NULL) {
      temp = cs;
      cs = cs->next;
      kfree(temp);
   }

   cept_socks = NULL;
}

/***********************************************************************
 **                   Utility functions                               **
 ***********************************************************************/

/*
 * Switch the given socket over to the normal IP ops.  We loose all control
 * of the socket here.
 */
static void unmanage(struct socket * sock) {
#if DEBUG>1
   printk("<1>IPcept (unmanage): unmanaging socket %x\n", sock);
#endif
   sock->ops = ipops;
   MOD_DEC_USE_COUNT;
}

/*
 * Print out an address in dot notation.  The address is assumed to be in
 * host byte order.
 */
static int sprintAddress(char *buf, unsigned long addr) {
   char *a;

   a = (char *) &addr;

   return sprintf(buf, "%d.%d.%d.%d", (0xff & a[3]), (0xff & a[2]), 
                                      (0xff & a[1]), (0xff & a[0]));
}

/***********************************************************************
 **                   Redirected calls                                **
 ***********************************************************************/

/*
 * Intercept calls to create.  If this isn't a TCP socket, forget it.
 */
static int cept_create(struct socket *sock, int protocol) {
#if DEBUG>1
   printk("<1>IPcept (cept_create): creating socket %x\n", sock);
#endif

   MOD_INC_USE_COUNT;

   /* do not intercept non-TCP sockets */
   if (sock->type != SOCK_STREAM) {
      unmanage(sock);
   }

   return ipops->create(sock, protocol);
}

/*
 * Intercept dup calls.  Since the new socket inherits IPcept operations
 * from the original socket, we must increment the use count.
 */
static int cept_dup(struct socket *newsock, struct socket *oldsock) {
#if DEBUG>1
   printk("<1>IPcept (cept_dup): creating socket %x from %x\n", 
          newsock, oldsock);
#endif

   MOD_INC_USE_COUNT;
   return ipops->dup(newsock, oldsock);
}

/*
 * Intercept release calls.  Free up any memory used and decrement use count.
 */
static int cept_release(struct socket *sock, struct socket *peer) {
#if DEBUG>1
   printk("<1>IPcept (cept_release): releasing socket %x\n",sock);
#endif

   /* in case this socket was managed, delete it */
   del_cept_socket(sock);
   MOD_DEC_USE_COUNT;

   return ipops->release(sock, peer);
}

static int cept_bind(struct socket *sock, struct sockaddr *addr, 
                     int sockaddr_len) {
   struct sockaddr_in *sin=(struct sockaddr_in *)addr;

   if (sockaddr_len < sizeof(struct sockaddr_in)) {
      return -EINVAL;
   }

   if ((sin->sin_addr.s_addr == INADDR_ANY) || 
       (ip_chk_addr(sin->sin_addr.s_addr) == IS_MYADDR)) {
      return ipops->bind(sock, addr, sockaddr_len);
   } else {
      struct cept *csp = lookup_socket(sock);

      /* must be superuser to masquerade */
      if (! suser()) {
         return -EPERM;
      }

      if (csp == NULL) {
         csp = add_socket(sock);
      }

#if DEBUG>0
   printk("<1>IPcept (cept_bind): binding socket %x to foreign address\n",sock);
#endif

      SET_HAS_ALT_LOCAL(csp);
      memcpy(&(csp->local_addr), addr, sockaddr_len);
   }
}

/*
 * Intercept connect calls.  If there is a proxy for our dest port,
 * change the destination address to point to the proxy.  If not,
 * and we're not managed for some other reason (perhaps masquerading),
 * we no longer need to manage this socket.
 */
static int cept_connect(struct socket *sock, struct sockaddr *servaddr,
                        int sockaddr_len, int flags) {
   struct cept *csp = lookup_socket(sock);

   if (sockaddr_len < sizeof(struct sockaddr_in)) {
      return -EINVAL;
   }

   if ( (! csp) || (! DONT_PROXY(csp)) ) {
      struct sockaddr_in *sin=(struct sockaddr_in *)servaddr;
      struct cept *proxy = lookup_proxy(ntohs(sin->sin_port));

      if ((proxy!=NULL) && (proxy->sk->num != 0)) {

         if (csp == NULL) {
            csp = add_socket(sock);
         }

         /* save the originally requested address */
         SET_HAS_ALT_REMOTE(csp);
         memcpy(&(csp->remote_addr), sin, sizeof(struct sockaddr_in));

         /* if SOCKADDR_ANY was requested, get address from proxy socket */
         if (csp->remote_addr.sin_addr.s_addr == 0) {
            csp->remote_addr.sin_addr.s_addr = proxy->sk->saddr;
         }

         /* replace address with a local address */
         sin->sin_addr.s_addr = INADDR_ANY;   /* local */
         sin->sin_port = htons(proxy->sk->num);

#if DEBUG>0
         printk("<1>IPcept (cept_connect): redirecting socket %x to %d %d\n",
                sock, ntohl(sin->sin_addr.s_addr), ntohs(sin->sin_port));
#endif
      }
   }

   /*
    * Unless there's some other reason we're managing this socket,
    * we can unmanage it.
    */
   if (! (csp && NEEDS_MANAGEMENT(csp)) ) {
      /* Port not intercepted; use normal operations */
      if (csp) {
         del_cept_socket(sock);
      }
      unmanage(sock);
   }

   return ipops->connect(sock, servaddr, sockaddr_len, flags);
}

static int cept_socketpair(struct socket *sock1, struct socket *sock2) {
   return ipops->socketpair(sock1, sock2);
}

/*
 * Intercept the accept call.  For the new socket, look for the peer socket 
 * and copy any alternate addresses.  If there's nothing special about this 
 * socket by now, there never will be, unmanage it.
 */
static int cept_accept(struct socket *sock, struct socket *newsock, 
                       int flags) {
   int res = ipops->accept(sock, newsock, flags);
   struct sock *sk=(struct sock *)newsock->data;
   struct cept *csp = NULL;
   struct cept *peer;

   if (res<0) {
      unmanage(newsock);
      return res;
   }

   peer = lookup_address(ntohl(sk->daddr), ntohs(sk->dummy_th.dest));
   if (peer != NULL) {
      csp = lookup_socket(newsock);
      if (csp == NULL) {
         csp = add_socket(newsock);
      }

      /* is the client masquerading? */
      if (HAS_ALT_LOCAL(peer)) {
         SET_HAS_ALT_REMOTE(csp);
         memcpy(&(csp->remote_addr), &(peer->local_addr), 
                                        sizeof(struct sockaddr_in));
#if DEBUG>1
         printk("<1>IPcept (accept): socket %x accepted connection from masquerading peer\n", sock);
#endif
      }

      /* was the client proxied? */
      if (HAS_ALT_REMOTE(peer)) {
         SET_HAS_ALT_LOCAL(csp);
         memcpy(&(csp->local_addr), &(peer->remote_addr), 
                                        sizeof(struct sockaddr_in));
#if DEBUG>1
         printk("<1>IPcept (accept): socket %x accepted proxied connection\n", sock);
#endif
      }
   }

   /* If we're not managing the new sock now, we no longer need to */
   if (! (csp && NEEDS_MANAGEMENT(csp)) ) {
      if (csp) {
         del_cept_socket(newsock);
      }
      unmanage(newsock);
   }

   return res;
}

/* 
 * If an alternate name of the type requested (peer or not) is requested,
 * use it.  Otherwise, fall through to the normal operation.  Note, this
 * function is also called during the return from accept().
 */
static int cept_getname(struct socket *sock, struct sockaddr *addr,
                        int *sockaddr_len, int peer) {
   struct cept *cp = lookup_socket(sock);

   if ((peer) && (cp != NULL) && HAS_ALT_REMOTE(cp)) {
      *sockaddr_len = sizeof(cp->remote_addr);
      memcpy(addr, &(cp->remote_addr), *sockaddr_len);
      return 0;
   } else if ((! peer) && (cp != NULL) && HAS_ALT_LOCAL(cp)) {
      *sockaddr_len = sizeof(cp->local_addr);
      memcpy(addr, &(cp->local_addr), *sockaddr_len);
      return 0;
   } else {
      return ipops->getname(sock, addr, sockaddr_len, peer);
   }
}

static int cept_select(struct socket *sock, int sel_type, 
                       select_table *wait) {
   return ipops->select(sock, sel_type, wait);
}

static int cept_ioctl(struct socket *sock, unsigned int cmd, 
                      unsigned long arg) {
   return ipops->ioctl(sock, cmd, arg);
}

static int cept_listen(struct socket *sock, int len) {
   return ipops->listen(sock, len);
}

static int cept_shutdown(struct socket *sock, int flags) {
   return ipops->shutdown(sock, flags);
}

/* 
 * Handle SOL_IPCEPT level calls or pass the call along to IP.  Most
 * calls require superuser privlidges.  This call frequently results
 * in the creation of a new cept struct to hold the info.
 */
static int cept_setsockopt(struct socket *sock, int level, int optname,
                           char *optval, int optlen) {
   struct sock *sk=(struct sock *)sock->data;

#if DEBUG>1
   printk("<1>IPcept (cept_setsockopt): called for %x with %d, %d\n", 
          sock, level, optname);
#endif

   if (level == SOL_IPCEPT) {
      int err=0;
      struct cept *csp = lookup_socket(sock);
      /* must be superuser to set most options */
      if (PRIVILIGED_OPTION(optname) && (! suser())) {
         return -EPERM;
      }

      if (csp == NULL) {
         csp = add_socket(sock);
      }

      if (optname == IPCEPT_INTERCEPT) {
         int val;

         if (optlen < sizeof(int)) {
            err = -EINVAL;
         }

         if (!err) {
            err=verify_area(VERIFY_READ, optval, sizeof(int));
         }

         if(!err) {
            val = get_user((int *) optval);

            /* Is there already a proxy for this port? */
            if (lookup_proxy(ntohs(val)) != NULL) {
               err = -EADDRINUSE;
               /* fall through for error handling */
            } else {
               /* proxy this port */
               SET_IS_PROXY(csp);
               if (csp->num_ports >= MAX_PROXY_PORTS) {
                  return -EPERM;
               }
               csp->redir_port[(csp->num_ports)++] = ntohs(val);
#if DEBUG>0
               printk("<1>%s: Socket %x proxies port %d to port %d\n",
                      "IPcept (setsockopt)", sock, ntohs(val), sk->num);
#endif
               return 0;  /* success! */
            }
         }
         /* on error, fall through to error handling code */

      } else if (optname == IPCEPT_MASQUERADE) {
         if (optlen < sizeof(struct sockaddr_in)) {
            err = -EINVAL;
         }

         if (!err) {
            err=verify_area(VERIFY_READ, optval, sizeof(struct sockaddr_in));
         }

         if (!err) {

#if DEBUG>0
   printk("<1>IPcept (cept_setsockopt): masquerading enabled on %x\n",sock);
#endif

            SET_HAS_ALT_LOCAL(csp);
            memcpy_fromfs(&(csp->local_addr), optval, 
                                             sizeof(struct sockaddr_in));
            return 0;
         }
         /* on error, fall through to error handling code */

      } else if (optname == IPCEPT_DONT_PROXY) {

#if DEBUG>0
   printk("<1>IPcept (cept_setsockopt): proxying disabled on %x\n",sock);
#endif

         SET_DONT_PROXY(csp);
         return 0;

      } else if (optname == IPCEPT_DONT_MASQUERADE) {

#if DEBUG>0
   printk("<1>IPcept (cept_setsockopt): masquerading disabled on %x\n",sock);
#endif

         SET_DONT_MASQUERADE(csp);
         return 0;

      } else if (optname == IPCEPT_UNMANAGE) {

         del_cept_socket(sock);
         unmanage(sock);
         return 0;

      } else {
         err = -ENOPROTOOPT;
         /* fall through to error handling code */
      }

      /* errors fall through to here */
      if (!NEEDS_MANAGEMENT(csp)) {
         del_cept_socket(sock);
      }
      return err;
   } else {
      return ipops->setsockopt(sock, level, optname, optval, optlen);
   }
}

static int cept_getsockopt(struct socket *sock, int level, int optname,
                           char *optval, int *optlen) {
   if ((level == SOL_SOCKET) && (optname == SO_BINDTODEVICE)) {
      struct cept *csp = lookup_socket(sock);
      if ((csp!=NULL) && (HAS_ALT_LOCAL(csp))) {
         struct ifreq req;
         int err=verify_area(VERIFY_WRITE,optval,sizeof(req));
         if (err<0) {
            return err;
         }
         if (csp->sk->bound_device) {
            strncpy(req.ifr_name, csp->sk->bound_device->name, 
                                           sizeof(req.ifr_name));
            (*(struct sockaddr_in *) &req.ifr_addr).sin_family =
                                               csp->sk->bound_device->family;
            (*(struct sockaddr_in *) &req.ifr_addr).sin_addr.s_addr = 
                                               csp->local_addr.sin_addr.s_addr;
         }
         memcpy_tofs(optval, &req, sizeof(req));
         return 0;
      }
   }
   return ipops->getsockopt(sock, level, optname, optval, optlen);
}

static int cept_fcntl(struct socket *sock, unsigned int cmd, 
                      unsigned long arg) {
   return ipops->fcntl(sock, cmd, arg);
}

static int cept_sendmsg(struct socket *sock, struct msghdr *m, int total_len, 
                        int nonblock, int flags) {
   return ipops->sendmsg(sock, m, total_len, nonblock, flags);
}

static int cept_recvmsg(struct socket *sock, struct msghdr *m, int total_len, 
                        int nonblock, int flags, int *addr_len) {
   return ipops->recvmsg(sock, m, total_len, nonblock, flags, addr_len);
}

/*
 * Structure to replace the normal IP operations structure with our own.
 */
static struct proto_ops IPcept_proto_ops = {
	AF_INET,

        cept_create,
        cept_dup,
        cept_release,   
        cept_bind,
        cept_connect,
        cept_socketpair,
        cept_accept,
        cept_getname,
        cept_select,    
        cept_ioctl,     
        cept_listen,
        cept_shutdown,
        cept_setsockopt,
        cept_getsockopt,
        cept_fcntl,
        cept_sendmsg,
        cept_recvmsg
};

/***********************************************************************
 **                   Procfs access                                   **
 ***********************************************************************/

/*
 * Handle reads to our status file in the procfs.
 */
static int ipcept_read(char *buf, char **start, off_t offset, int len, 
                       int unused) {
   int limit = PAGE_SIZE - 160;
   struct cept *cp;

   len=0;

   for (cp = cept_socks; cp != NULL; cp = cp->next) {
#if DEBUG>0
      len += sprintf(buf+len,"%x:  ", cp->sock);
#endif

      len += sprintAddress(buf+len, ntohl(cp->sk->saddr));
      len += sprintf(buf+len,":%d ", cp->sk->num);
      if (IS_PROXY(cp)) {
         int i;
         len += sprintf(buf+len, "[");
         for (i=0; i<cp->num_ports; i++) {
            len += sprintf(buf+len, "%d", cp->redir_port);
            if ((i+1) < cp->num_ports) {
               len += sprintf(buf+len, ",");
            }
         }
         len += sprintf(buf+len, "]");
      }
      if (HAS_ALT_LOCAL(cp)) {
         len += sprintf(buf+len, "(");
         len += sprintAddress(buf+len, ntohl(cp->local_addr.sin_addr.s_addr));
         len += sprintf(buf+len, ":%d)	", ntohs(cp->local_addr.sin_port));
      } else {
         len += sprintf(buf+len, "		");
      }
      len += sprintf(buf+len, "-> ");
      len += sprintAddress(buf+len, ntohl(cp->sk->daddr));
      len += sprintf(buf+len, ":%d ", ntohs(cp->sk->dummy_th.dest));
      if (HAS_ALT_REMOTE(cp)) {
         len += sprintf(buf+len, "(");
         len += sprintAddress(buf+len, ntohl(cp->remote_addr.sin_addr.s_addr));
         len += sprintf(buf+len, ":%d) ", ntohs(cp->remote_addr.sin_port));
      }
      len += sprintf(buf+len,"\n");
      if (len>limit) {
         return len;
      }
   }
   return len;
}

/*
 * Procfs dir entry structure
 */
struct proc_dir_entry ipcept_proc_entry = {
        0,			/* inode */
	6, "IPcept",		/* name len and name */
	S_IFREG | S_IRUGO, 	/* perms */
	1, 0, 0,		/* nliks, owner, group */
	0,			/* size (unused) */
	NULL,			/* ops */
	&ipcept_read		/* read func */
};

/***********************************************************************
 **                   Module setup and cleanup                        **
 ***********************************************************************/

/*
 * Setup the newly loaded module.
 */
int init_module(void) {
#if DEBUG>0
   printk("<1>IPcept: starting up\n");
#endif

   cept_socks = NULL;

   /* Replace the IP operations with our own.  Get back the old IP ops */
   ipops = sock_replace(IPcept_proto_ops.family, &IPcept_proto_ops);

#if DEBUG>0
   printk("<1>IPcept: replaced ip protocol\n");
#endif

   /* Register our status file in procfs (under net) */
   proc_register_dynamic(&proc_net, &ipcept_proc_entry);

   return 0;
}

/*
 * Cleanup the module for shutdown.
 */
void cleanup_module(void) {
   /* put the old IP operations back */
   sock_unregister(AF_INET);
   sock_register(AF_INET, ipops);

#if DEBUG>0
   printk("<1>IPcept: restored ip protocol\n");
#endif

   /* Remove any remaining allocated structures (there shouldn't be any) */
   cleanup_cept_socks();

   /* Unregister our procfs file */
   proc_net_unregister(ipcept_proc_entry.low_ino);

#if DEBUG>0
   printk("<1>IPcept: shutting down\n");
#endif
}


#define SOL_IPCEPT		99
#define IPCEPT_INTERCEPT	1
#define IPCEPT_MASQUERADE	2
#define IPCEPT_DONT_PROXY	3
#define IPCEPT_DONT_MASQUERADE	4
#define IPCEPT_UNMANAGE		5

#define MAX_PROXY_PORTS		10  /* number of ports a socket can proxy */

#ifdef __KERNEL__

#define UNPRIVILIGED_OPTION(optname) ((optname == IPCEPT_DONT_PROXY) || \
                                      (optname == IPCEPT_DONT_MASQUERADE) || \
                                      (optname == IPCEPT_UNMANAGE))
#define PRIVILIGED_OPTION(optname) (! UNPRIVILIGED_OPTION(optname))

#define CEPT_PROXY		0x1
#define CEPT_ALT_LOCAL		0x2
#define CEPT_ALT_REMOTE		0x4
#define CEPT_DONT_PROXY		0x8
#define CEPT_DONT_MASQUERADE	0x10

#define IS_PROXY(cp)			((cp)->flags & CEPT_PROXY)
#define SET_IS_PROXY(cp)		(cp)->flags |= CEPT_PROXY

#define HAS_ALT_LOCAL(cp)		((cp)->flags & CEPT_ALT_LOCAL)
#define SET_HAS_ALT_LOCAL(cp)		(cp)->flags |= CEPT_ALT_LOCAL

#define HAS_ALT_REMOTE(cp)		((cp)->flags & CEPT_ALT_REMOTE)
#define SET_HAS_ALT_REMOTE(cp)		(cp)->flags |= CEPT_ALT_REMOTE

#define DONT_PROXY(cp)			((cp)->flags & CEPT_DONT_PROXY)
#define SET_DONT_PROXY(cp)		(cp)->flags |= CEPT_DONT_PROXY

#define DONT_MASQUERADE(cp)		((cp)->flags & CEPT_DONT_MASQUERADE)
#define SET_DONT_MASQUERADE(cp)		(cp)->flags |= CEPT_DONT_MASQUERADE

#define NEEDS_MANAGEMENT(cp)		(cp->flags != 0)

struct cept {
   int flags;
   struct sockaddr_in local_addr;  /* other local address (net byte order) */
   struct sockaddr_in remote_addr; /* other remote address (net byte order) */
   int num_ports;                  /* number of redirected ports */
   unsigned short redir_port[MAX_PROXY_PORTS];
                                   /* proxy port (in host byte order) */
   struct socket *sock;            /* a pointer to the socket */
   struct sock *sk;
   struct cept *next;
};
#endif

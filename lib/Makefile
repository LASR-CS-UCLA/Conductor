INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/linux/ \
           -I/usr/local/java/include/genunix/

NET_OBJS = FMG_Conductor_net_ServerSocketControl.o \
           FMG_Conductor_net_SocketControl.o \
           FMG_Conductor_net_FWControl.o \
           util.o

UTIL_OBJS = FMG_Conductor_util_Measure.o

all: libnetctl.so.1.0 libcondutil.so.1.0

libnetctl.so.1.0: $(NET_OBJS)
	cc -shared -Wl,-soname,libnetctl.so.1 -o libnetctl.so.1.0 $(NET_OBJS)

libcondutil.so.1.0: $(UTIL_OBJS)
	cc -shared -Wl,-soname,libcondutil.so.1 -o libcondutil.so.1.0 $(UTIL_OBJS)

clean:
	rm -f libnetctl.so.1.0 $(NET_OBJS)
	rm -f libcondutil.so.1.0 $(UTIL_OBJS)

removelinks:
	rm -f libnetctl.so libnetctl_g.so libnetctl.so.1
	rm -f libcondutil.so libcondutil_g.so libcondutil.so.1

immaculate: clean removelinks

links: removelinks
	ln -s libnetctl.so.1.0 libnetctl.so.1
	ln -s libnetctl.so.1 libnetctl.so
	ln -s libnetctl.so libnetctl_g.so
	ln -s libcondutil.so.1.0 libcondutil.so.1
	ln -s libcondutil.so.1 libcondutil.so
	ln -s libcondutil.so libcondutil_g.so

.c.o:
	cc -fPIC -c $(INCLUDES) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $<

INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/linux/ \
           -I/usr/local/java/include/genunix/

UTIL_OBJS = FMG_Conductor_util_Measure.o

NET_OBJS = socket_funcs.o \
           FMG_Conductor_net_SocketOps.o

all: libcondutil.so libcondnet.so

libcondutil.so: $(UTIL_OBJS)
	cc -shared -Wl,-soname,libcondutil.so -o libcondutil.so $(UTIL_OBJS)

libcondnet.so: $(NET_OBJS)
	cc -shared -Wl,-soname,libcondnet.so -o libcondnet.so $(NET_OBJS)

clean:
	rm -f libcondutil.so $(UTIL_OBJS)
	rm -f libcondnet.so $(NET_OBJS)

.c.o:
	cc -fPIC -c $(INCLUDES) $(CFLAGS) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $(CFLAGS) $<

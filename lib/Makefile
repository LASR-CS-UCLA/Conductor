TARGETS = libcondutil.so libcondnet.so

include ../Makefile.in

INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/linux/ \
           -I/usr/local/java/include/genunix/

UTIL_OBJS = FMG_Conductor_util_Measure.o \
            FMG_Conductor_util_ExternalInfo.o \
            FMG_Conductor_util_StorageAccess.o \

NET_OBJS = FMG_Conductor_net_SocketOps.o

libcondutil.so: $(UTIL_OBJS)
	cc -shared -Wl,-soname,libcondutil.so -o libcondutil.so $(UTIL_OBJS)

libcondnet.so: $(NET_OBJS)
	cc -shared -Wl,-soname,libcondnet.so -o libcondnet.so $(NET_OBJS)

cleanlocal::
	rm -f libcondutil.so $(UTIL_OBJS)
	rm -f libcondnet.so $(NET_OBJS)

installlocal:: $(TARGETS)
	install -d $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondutil.so $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondnet.so $(HOME_INSTALL_DIR)/lib

.c.o:
	cc -fPIC -c $(INCLUDES) $(CFLAGS) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $(CFLAGS) $<

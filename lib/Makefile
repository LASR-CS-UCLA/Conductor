TARGETS = libcondutil.so libcondnet.so libcondext.so

PROJECT_DIR = ..

include ../Makefile.in

INCLUDES = -I$(JAVA_HOME)/include/ \
           -I$(JAVA_HOME)/linux/ \
           -I$(JAVA_HOME)/include/genunix/

UTIL_OBJS = FMG_Conductor_util_Measure.o \
            FMG_Conductor_util_ExternalInfo.o \
            FMG_Conductor_util_StorageAccess.o \

NET_OBJS = FMG_Conductor_net_SocketOps.o

EXT_OBJS = FMG_ConductorExt_adaptors_tools_RegEx.o \

libcondutil.so: $(UTIL_OBJS)
	cc -shared -Wl,-soname,libcondutil.so -o libcondutil.so $(UTIL_OBJS)

libcondnet.so: $(NET_OBJS)
	cc -shared -Wl,-soname,libcondnet.so -o libcondnet.so $(NET_OBJS)

libcondext.so: $(EXT_OBJS)
	cc -shared -Wl,-soname,libcondext.so -o libcondext.so $(EXT_OBJS)

cleanlocal::
	rm -f libcondutil.so $(UTIL_OBJS)
	rm -f libcondnet.so $(NET_OBJS)
	rm -f libcondext.so $(EXT_OBJS)

installlocal:: $(TARGETS)
	install -d $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondutil.so $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondnet.so $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondext.so $(HOME_INSTALL_DIR)/lib

.c.o:
	cc -fPIC -c $(INCLUDES) $(CFLAGS) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $(CFLAGS) $<

TARGETS = libcondutil.so libcondnet.so libcondext.so

PROJECT_DIR = ..

include ../Makefile.in

local::
	@[ ! -f "$(LIB_AA)" ] || make libcondaa.so

INCLUDES = -I$(PROJECT_DIR)/java_home/include/ \
           -I$(PROJECT_DIR)/java_home/linux/ \
           -I$(PROJECT_DIR)/java_home/include/genunix/

#
# Defs for "libcondutil"
#
UTIL_OBJS = FMG_Conductor_util_Measure.o \
            FMG_Conductor_util_ExternalInfo.o \
            FMG_Conductor_util_StorageAccess.o \
            md5crypt.o \

UTIL_JNI_HEADERS = FMG_Conductor_util_Measure.h \
                   FMG_Conductor_util_ExternalInfo.h \
                   FMG_Conductor_util_StorageAccess.h \

#
# Defs for "libcondnet"
#
NET_OBJS = FMG_Conductor_net_SocketOps.o

NET_JNI_HEADERS = FMG_Conductor_net_SocketOps.h

#
# Defs for "libcondext"
#
EXT_OBJS = FMG_ConductorExt_adaptors_tools_RegEx.o

EXT_JNI_HEADERS = FMG_ConductorExt_adaptors_tools_RegEx.h

#
# Defs for "libcondaa"
#

AA_OBJS = FMG_ConductorExt_adaptors_tools_image_RenderAsciiImage.o
AA_JNI_HEADERS = FMG_ConductorExt_adaptors_tools_image_RenderAsciiImage.h

#
# Build the headers
#
#   Note: Implicit rules only build targets of the same name as the source, 
#   so use this kludge (MAKE_JNI_HEADERS) instead!
#

$(UTIL_JNI_HEADERS): $(PROJECT_DIR)/java_home
$(NET_JNI_HEADERS): $(PROJECT_DIR)/java_home
$(EXT_JNI_HEADERS): $(PROJECT_DIR)/java_home
$(AA_JNI_HEADERS): $(PROJECT_DIR)/java_home

MAKE_JNI_HEADERS =                                      \
  @(CLASSPATH=$(PROJECT_DIR)/Classes ;                  \
    TARGET=`echo $@ | sed 's/\.h$$//;s/_/\./g'` ;         \
    echo "javah -jni $$TARGET" ;                        \
    $(PROJECT_DIR)/java_home/bin/javah -jni $$TARGET )

CLASS_BASE_DIR=$(PROJECT_DIR)/Classes/FMG/Conductor
EXT_BASE_DIR=$(PROJECT_DIR)/Classes/FMG/ConductorExt

FMG_Conductor_util_Measure.h: $(CLASS_BASE_DIR)/util/Measure.class
	$(MAKE_JNI_HEADERS)
FMG_Conductor_util_ExternalInfo.h: $(CLASS_BASE_DIR)/util/ExternalInfo.class
	$(MAKE_JNI_HEADERS)
FMG_Conductor_util_StorageAccess.h: $(CLASS_BASE_DIR)/util/StorageAccess.class
	$(MAKE_JNI_HEADERS)

FMG_Conductor_net_SocketOps.h: $(CLASS_BASE_DIR)/net/SocketOps.class
	$(MAKE_JNI_HEADERS)

FMG_ConductorExt_adaptors_tools_RegEx.h: \
             $(EXT_BASE_DIR)/adaptors/tools/RegEx.class 
	$(MAKE_JNI_HEADERS)

FMG_ConductorExt_adaptors_tools_image_RenderAsciiImage.h : \
             $(EXT_BASE_DIR)/adaptors/tools/image/RenderAsciiImage.class
	$(MAKE_JNI_HEADERS)

.SUFFIXES: .java .class

.java.class:
	@(cd `dirname $@` && make `basename $@`)

#
# Build the objects
#

$(UTIL_OBJS) $(NET_OBJS) $(EXT_OBJS) $(AA_OBJS): $(PROJECT_DIR)/java_home

$(UTIL_OBJS): $(UTIL_JNI_HEADERS)
$(NET_OBJS): $(NET_JNI_HEADERS)
$(EXT_OBJS): $(EXT_JNI_HEADERS)
$(AA_OBJS): $(AA_JNI_HEADERS)

.c.o:
	cc -fPIC -c $(INCLUDES) $(CFLAGS) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $(CFLAGS) $<

#
# Build the libs
#

libcondutil.so: $(UTIL_OBJS)
	cc -lcrypt -lcrypto -shared -Wl,-soname,libcondutil.so -o libcondutil.so $(UTIL_OBJS)

libcondnet.so: $(NET_OBJS)
	cc -shared -Wl,-soname,libcondnet.so -o libcondnet.so $(NET_OBJS)

libcondext.so: $(EXT_OBJS)
	cc -shared -Wl,-soname,libcondext.so -o libcondext.so $(EXT_OBJS)

libcondaa.so: $(AA_OBJS)
	cc -laa -shared -Wl,-soname,libcondaa.so -o libcondaa.so $(AA_OBJS)

#
# Other stuff
#

cleanlocal::
	rm -f libcondutil.so $(UTIL_OBJS) $(UTIL_JNI_HEADERS)
	rm -f libcondnet.so $(NET_OBJS) $(NET_JNI_HEADERS)
	rm -f libcondext.so $(EXT_OBJS) $(EXT_JNI_HEADERS)
	rm -f libcondaa.so $(AA_OBJS) $(AA_JNI_HEADERS)

installlocal:: $(TARGETS)
	install -d $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondutil.so $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondnet.so $(HOME_INSTALL_DIR)/lib
	install -m 644 libcondext.so $(HOME_INSTALL_DIR)/lib
	@[ ! -f libcondaa.so ] ||                                      \
	   (echo install -m 644 libcondaa.so $(HOME_INSTALL_DIR)/lib ; \
	   install -m 644 libcondaa.so $(HOME_INSTALL_DIR)/lib)

INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/genunix/

OBJS = FMG_Conductor_Util_ServerSocketControl.o \
       FMG_Conductor_Util_SocketControl.o \
       FMG_Conductor_Util_FWControl.o \
       util.o

all: libnetctl.so.1.0

libnetctl.so.1.0: $(OBJS)
	cc -shared -Wl,-soname,libnetctl.so.1 -o libnetctl.so.1.0 $(OBJS)

clean:
	rm -f libnetctl.so.1.0 $(OBJS)

removelinks:
	rm -f libnetctl.so libnetctl_g.so libnetctl.so.1

immaculate: clean removelinks

links: removelinks
	ln -s libnetctl.so.1.0 libnetctl.so.1
	ln -s libnetctl.so.1 libnetctl.so
	ln -s libnetctl.so libnetctl_g.so

.c.o:
	cc -fPIC -c $(INCLUDES) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $<

INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/linux/ \
           -I/usr/local/java/include/genunix/

UTIL_OBJS = FMG_Conductor_util_Measure.o

all: libcondutil.so.1.0

libcondutil.so.1.0: $(UTIL_OBJS)
	cc -shared -Wl,-soname,libcondutil.so.1 -o libcondutil.so.1.0 $(UTIL_OBJS)

clean:
	rm -f libcondutil.so.1.0 $(UTIL_OBJS)

removelinks:
	rm -f libcondutil.so libcondutil_g.so libcondutil.so.1

immaculate: clean removelinks

links: removelinks
	ln -s libcondutil.so.1.0 libcondutil.so.1
	ln -s libcondutil.so.1 libcondutil.so
	ln -s libcondutil.so libcondutil_g.so

.c.o:
	cc -fPIC -c $(INCLUDES) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $<

IPcept.o: IPcept.c IPcept.h
	gcc -O2 -c IPcept.c -o IPcept.o -I /usr/src/linux/include

start:
	sudo /sbin/insmod IPcept.o

stop:
	sudo /sbin/rmmod IPcept

clean:
	rm -f IPcept.o

IPcept.o: IPcept.c IPcept.h
	gcc -O2 -c IPcept.c -o IPcept.o -I /usr/src/linux/include

start:
	sudo insmod IPcept.o

stop:
	sudo rmmod IPcept.o

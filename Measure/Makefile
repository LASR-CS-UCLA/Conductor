TARGETS = transprox pingpong pumper

CFLAGS = -g

all: $(TARGETS)

pingpong: pingpong.o clientserverbase.o
pumper: pumper.o clientserverbase.o
closetest: closetest.o clientserverbase.o

clean:
	rm -f $(TARGETS) *.o

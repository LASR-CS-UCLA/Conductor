TARGETS = transprox pingpong pumper startup

CFLAGS = -g

all: $(TARGETS)

pingpong: pingpong.o clientserverbase.o
pumper: pumper.o clientserverbase.o
closetest: closetest.o clientserverbase.o
startup: startup.o

clean:
	rm -f $(TARGETS) *.o

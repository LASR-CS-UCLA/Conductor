TARGETS = ServerSocketControl.class \
          SocketControl.class \
          FWControl.class \
          OutputCounter.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

TARGETS = ServerSocketControl.class \
          SocketControl.class \
          FWControl.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<

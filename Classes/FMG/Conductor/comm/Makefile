TARGETS = NodeID.class \
          ConnID.class \
          Message.class \
          MessageInputStream.class \
          MessageOutputStream.class \
          MessageFlowClosed.class \
          MessageQueue.class \
          MessageSync.class \
          Interceptor.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

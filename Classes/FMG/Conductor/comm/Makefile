TARGETS = ConnID.class \
          Message.class \
          MessageFactory.class \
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

TARGETS = NodeID.class \
          ConnID.class \
          Message.class \
          MessageInputStream.class \
          MessageOutputStream.class \
          BasicMessageInputStream.class \
          BasicMessageOutputStream.class \
          MessageFlowClosed.class \
          MessageQueue.class \
          MessageSync.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

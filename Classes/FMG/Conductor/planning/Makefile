TARGETS = PathClosed.class \
          PathID.class \
          MessageQueue.class \
          MessageSync.class \
          PlanCommMgr.class \
          Path.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<

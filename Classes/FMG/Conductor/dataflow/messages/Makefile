TARGETS = \
          ConnectionInit.class \
          DataBlock.class \
          DataFragment.class \
          EOF.class \
          SwitchPlan.class \
          InterfaceControl.class \
          SegmentAck.class \
          Shutdown.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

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

local: $(TARGETS)

all: local
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make all) \
	done

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

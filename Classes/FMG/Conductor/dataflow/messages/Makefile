TARGETS = \
          ConnectionInit.class \
          DataBlock.class \
          DataSegment.class \
          EOF.class \
          SwitchPlan.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

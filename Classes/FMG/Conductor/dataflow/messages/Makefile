TARGETS = \
          ConnectionInit.class \
          DataBlock.class \
          DataFragment.class \
          EOF.class \
          SwitchPlan.class \
          InterfaceControl.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

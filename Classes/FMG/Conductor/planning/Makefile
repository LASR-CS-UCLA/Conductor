SUBDIRS = comm messages

TARGETS = Planner.class \
          EnvMonitor.class \
          StaticPlanner.class \
          PlanCommMgr.class \
          Path.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
	done

.java.class:
	javac -g $<

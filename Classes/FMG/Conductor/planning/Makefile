SUBDIRS = comm messages

TARGETS = Planner.class \
          PlanCommMgr.class \
          Path.class \
	  PlanningInfo.class \
	  PlanDistro.class \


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

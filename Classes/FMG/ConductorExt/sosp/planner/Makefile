SUBDIRS = 

TARGETS = PLAN.class \
          PlanInfo.class \
          EnvMonitorExt.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f *.class

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
	done

.java.class:
	javac -g $<

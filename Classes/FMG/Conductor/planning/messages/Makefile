TARGETS = PlanningMessage.class \
          TriggerPlanning.class \
          PathRequest.class \
          PlanPathInit.class \
          PlanningInfo.class \
          PlanningDone.class \
          PlanDistro.class \

.SUFFIXES: .java .class

local: $(TARGETS)

all: local
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make all) \
	done

clean:
	rm -f $(TARGETS) *.class

allclean: clean

.java.class:
	javac -g $<

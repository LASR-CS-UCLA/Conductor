TARGETS = PlanningMessage.class \
          TriggerPlanning.class \
          PathRequest.class \
          PlanPathInit.class \
          PlanningInfo.class \
          PlanningDone.class \
          PlanDistro.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS) *.class

allclean: clean

.java.class:
	javac -g $<

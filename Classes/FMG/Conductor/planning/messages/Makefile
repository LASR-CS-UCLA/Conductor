TARGETS = PlanningMessage.class \
          RootStartup.class \
          PathRequest.class \
          PlanPathInitMessage.class \
          PlanningDone.class \
          SecPlanningInfo.class \
          SecPlanDistro.class \


.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

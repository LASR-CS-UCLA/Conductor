TARGETS = PlanningMessage.class \
          RootStartup.class \
          PathRequest.class \
          PlanPathInitMessage.class \
          PlanningInfo.class \
          PlanningDone.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<

TARGETS = PlanningMessage.class \
          RootStartup.class \
          PathRequest.class \
          PlanPathInitMessage.class \
          PlanningInfo.class \
          PlanningDone.class \
          PlanDistro.class \
          PlanningOutputStream.class \
          PlanningInputStream.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

TARGETS = PlanningMessage.class \
          PathRequest.class \
          PlanPathInitMessage.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<

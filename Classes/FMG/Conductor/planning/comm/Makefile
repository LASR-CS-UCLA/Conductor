TARGETS = PlanningInputStream.class \
          PlanningOutputStream.class \
          PathAcceptor.class \
          PathFinder.class \
          PlanCommIn.class \
          PlanCommOut.class \
          PlanCommServer.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<

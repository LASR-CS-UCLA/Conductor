TARGETS = PlanningInputStream.class \
          PlanningOutputStream.class \
          PathAcceptor.class \
          PathFinder.class \
          PlanComm.class \
          PlanCommServer.class \

.SUFFIXES: .java .class

local: $(TARGETS)

all: local
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make all) \
	done

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

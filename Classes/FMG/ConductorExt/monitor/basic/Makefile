SUBDIRS = 

TARGETS = CommStats.class \
          BasicMonitor.class \
          ProbeHandler.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS) *.class

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
	done

.java.class:
	javac -g $<

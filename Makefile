SUBDIRS = Classes/comm \
          Classes/dataflow \
          Classes/net \
          Classes/planning \
          Classes/util \

TARGETS = Conductor.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
        done

.java.class:
	javac -g $<

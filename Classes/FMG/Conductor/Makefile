SUBDIRS = comm \
          net \
          util \
          monitor \
          planning \
          dataflow \
          security \

TARGETS = Conductor.class \
          Interface.class \

.SUFFIXES: .java .class

local: $(TARGETS)

all: local
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make all) \
        done

clean:
	rm -f $(TARGETS)

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
        done

.java.class:
	javac -g $<

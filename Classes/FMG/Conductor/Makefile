SUBDIRS = comm \
          net \
          util \
          monitor \
          planning \
          dataflow \

TARGETS = Conductor.class \
          Interface.class \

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

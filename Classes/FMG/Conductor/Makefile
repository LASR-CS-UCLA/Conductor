SUBDIRS = comm \
          dataflow \
          net \
          planning \
	  sosp \
          util \

TARGETS = Conductor.class \

.SUFFIXES: .java .class

all: $(TARGETS)
	(cd dataflow/adaptors ; make)

clean:
	rm -f $(TARGETS)

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
        done

.java.class:
	javac -g $<

TARGETS = IntP.class \
          Measure.class \
          Timeable.class \
          Timer.class \
          Recyclable.class \
          Recycler.class \
          Job.class \
          RecyclableThread.class \
          ThreadRecycler.class \
          Debug.class \
          Direction.class \
          LLElem.class \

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

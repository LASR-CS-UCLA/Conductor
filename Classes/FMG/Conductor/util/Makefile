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

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

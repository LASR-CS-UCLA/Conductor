TARGETS = InterruptableByteArrayOutputStream.class \
          Timeable.class \
          Timer.class \
          Recyclable.class \
          Recycler.class \
          Job.class \
          RecyclableThread.class \
          ThreadRecycler.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

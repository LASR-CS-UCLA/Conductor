TARGETS = Timeable.class \
          Timer.class \
          Recyclable.class \
          Recycler.class \
          RecyclableThread.class \
          ThreadRecycler.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<

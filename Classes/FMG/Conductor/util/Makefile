TARGETS = Timeable.class \
          Timer.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<

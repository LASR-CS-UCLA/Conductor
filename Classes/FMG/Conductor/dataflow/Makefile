SUBDIRS = comm messages

TARGETS = AsyncEventException.class \
          BiDirHandler.class \
          Gap.class \
          Window.class \
          Flow.class \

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

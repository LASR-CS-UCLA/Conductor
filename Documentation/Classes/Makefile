PROJECT_DIR = ../..

include $(PROJECT_DIR)/Makefile.in

all:: .opts
	@make .documentation.target EXTRA_OPTS="`cat .opts`"

.opts: $(PROJECT_DIR)/.java_version
	@(optsfile=.opts.`cat $(PROJECT_DIR)/.java_version`; \
	if [ -f $$optsfile ]; then                           \
	   cp $$optsfile .opts;                              \
	else                                                 \
	   cp .opts.default .opts;                           \
	fi)

.documentation.target: $(PROJECT_DIR)/java_home
	 $(PROJECT_DIR)/java_home/bin/javadoc $(EXTRA_OPTS)           \
	        -author -version -private                             \
                -classpath ../../Classes:$(IPCEPT_PATH):$${CLASSPATH} \
		FMG.Conductor FMG.Conductor.util                      \
		FMG.Conductor.comm FMG.Conductor.net                  \
		FMG.Conductor.planning FMG.Conductor.planning.comm    \
		FMG.Conductor.planning.messages                       \
		FMG.Conductor.security                                \
		FMG.Conductor.dataflow FMG.Conductor.dataflow.comm    \
		FMG.Conductor.dataflow.messages                       \
		FMG.Conductor.monitor
	@touch .documentation.target

clean::
	rm -f *.html package-list stylesheet.css
	rm -fr FMG
	rm -f .opts
	rm -f .documentation.target

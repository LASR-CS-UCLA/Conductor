all: clean
	javadoc -author -version -private \
		-sourcepath ../../JavaClasses:/usr/local/JavaClasses/IPcept.jar:/usr/local/java/lib/classes.zip:${CLASSPATH} \
		FMG.Conductor FMG.Conductor.util\
		FMG.Conductor.comm FMG.Conductor.net \
		FMG.Conductor.planning FMG.Conductor.planning.comm \
		FMG.Conductor.planning.messages \
		FMG.Conductor.security \
		FMG.Conductor.dataflow FMG.Conductor.dataflow.comm \
		FMG.Conductor.dataflow.messages \
		FMG.Conductor.monitor

clean:
	rm -f *.html

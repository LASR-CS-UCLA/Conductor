all: .documentation.target

.documentation.target:
	javadoc -author -version -private \
		-sourcepath ../../Classes:/usr/local/JavaClasses/IPcept.jar:/usr/local/java/lib/classes.zip:${CLASSPATH} \
		FMG.Conductor FMG.Conductor.util\
		FMG.Conductor.comm FMG.Conductor.net \
		FMG.Conductor.planning FMG.Conductor.planning.comm \
		FMG.Conductor.planning.messages \
		FMG.Conductor.security \
		FMG.Conductor.dataflow FMG.Conductor.dataflow.comm \
		FMG.Conductor.dataflow.messages \
		FMG.Conductor.monitor
	@touch .documentation.target

clean:
	rm -f *.html package-list stylesheet.css
	rm -f .documentation.target

# Don't install documentation (for now)
install:

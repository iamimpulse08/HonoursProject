# HonoursProject
My honours project after restructuring. I was forced to manually create and copy over everything from my last commit (roughly) on the "multiple classes" branch.


The structure of my project is as follows:
- benchmark-core: Orchestration of the benchmarking process, interacting with all other components, but is not critically dependent on them working.
- data-generation: Generation of persons data used for benchmarks.
- jmh-benchmark-collections: All benchmarks are stored here, and are run by the benchmark-core, where a "ClassRegistry" exists, which is a collection of all benchmarks that were conducted during the honours project, where all previouly conducted benchmarks are commented out, with most recent ones not being commented.
- resultaggregator: Aggregates the results of the benchmarks from raw results, and outputs them in a human and machine readable format, as CSV files for use with python.
- utility: Hosts all utility methods (typically I/O operations) used across the project, to cut down on code duplication.



The project uses R, Python for data analysis and visualisation, where Python became mostly necessary due to R learning curve, but remains a fundamental part of the process, as it converts data into dataframes, and outputs raw value files - although this could be done better.

The project must be build into a jar file using "maven clean package" in the root directory, and then run using "sudo java -jar benchmark-core/target/BenchmarkCore.jar", with additional arguments passed. Details of these can be found by attempting to run the Jar with no arguments, or parsing the original source files.


Notably "-name" must be included, but is not mandatory, and refrain from using "_ or -" as the delimiter as it breaks parsing.

For example: sudo java -jar benchmark-core/target/BenchmarkCore.jar -name="Benchmark Testing XYZ 142" -f 100. 


This indicates the name is "Benchmark Testing XYZ 142", and the number of forks to use is 100.


The JARS folder is mandatory to execution, and is where the modified JARs are stored. mandatory jars are titled: "joularjx-3.0.jar" and "joularjx-core-3.1.1.jar", and "commons-collections4-ApacheRemovedDecorator_Concrete.jar".


It may be required to install the "commons-collections4-ApacheRemovedDecorator_Concrete.jar" file through Maven, as it is not included in the project due the hot-swap dependency of the project.

This can be done through the following command:
"mvn install:install-file     -Dfile=/home/kieran/IdeaProjects/HonoursProject/jars/commons/commons-collections4-ApacheRemovedDecorator     -DgroupId=org.apache.commons     -DartifactId=commons-collections4-ApacheRemovedDecorator     -Dversion=4.6.0-SNAPSHOT     -Dpackaging=jar"





All code except "JoularJX" and "Commons" directories are mine, these other directories are libraries modified in compliance with provided licenses. The source code includes the changes.





To re-create a specific dataset, modify source "ClassRegistry" source code, by uncommenting specific benchmarks, compile with the aformentioned command, and then run through command line on Linux.

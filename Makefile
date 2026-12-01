all:
	mkdir -p bin
	javac -d bin src_grafo/*.java algoritmos/*.java
	java -cp bin src_grafo.main

test:
	mkdir -p bin
	javac -d bin src_grafo/*.java algoritmos/*.java
	java -cp bin src_grafo.main teste

clean:
	rm -rf bin

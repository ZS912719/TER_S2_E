# path/TER_S2_E/train.sh
#!/bin/bash

echo "==============================================="
echo " PACMAN TACTICAL AI - HEADLESS TRAINING SCRIPT"
echo "==============================================="

echo ">>> Compiling latest source code..."
mvn clean compile


echo ">>> Booting Headless Trainer Environment..."

export MAVEN_OPTS="-Xmx2048m -Xms512m -XX:+UseG1GC"

mvn exec:java -Dexec.mainClass="com.pacman.engine.HeadlessTrainer"

echo "==============================================="
echo " Training Process Terminated. Q-Table memory saved."
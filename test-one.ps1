$root = "C:\Users\25013\daijia-system"
$mvn = "C:\Users\25013\.m2\wrapper\dists\apache-maven-3.9.9-bin\4nf9hui3q3djbarqar9g711ggc\apache-maven-3.9.9\bin\mvn.cmd"
cd $root
& $mvn -pl "daijia-service/service-auth" spring-boot:run -q

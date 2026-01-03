package edu.zju.record.ifly;

public class EsrTestData {

    enum EsrFsaEnum {
        APP("App.txt");
//        ONE("One.txt"),
//        TWO("Two.txt");

        String path;

        EsrFsaEnum(String path) {
            this.path = path;
        }

        public String getPath() {
            return path;
        }
    }
}

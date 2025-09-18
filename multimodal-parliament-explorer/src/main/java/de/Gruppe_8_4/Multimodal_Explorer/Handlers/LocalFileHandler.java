package de.Gruppe_8_4.Multimodal_Explorer.Handlers;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class LocalFileHandler{
    /**
     * Save a file to temporary directory
     *
     * @param fileName String
     * @param file     byte[]
     * @return int - Execution Code
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    public int saveTemporaryFile(String fileName, byte[] file){
        try{
            if (!new java.io.File("./temp").exists()) {
                new java.io.File("./temp").mkdir();
            }
            java.io.FileOutputStream fos = new java.io.FileOutputStream("./temp/" + fileName);
            fos.write(file);
            fos.close();
            return 0;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return -999;
        } catch (IOException e) {
            e.printStackTrace();
            return -999;
        }
    }

    /**
     * Read a file from temporary directory in Bytes
     *
     * @param fileName String
     * @return byte[] - FileContents
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    public byte[] readTemporaryFileinBytes(String fileName){
        byte[] file = null;
        try{
            java.io.FileInputStream fis = new java.io.FileInputStream("./temp/" + fileName);
            file = new byte[fis.available()];
            fis.read(file);
            fis.close();
            return file;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Read a file from temporary directory
     *
     * @param fileName String
     * @return File - File
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    public File readTemporaryFile(String fileName){
        return new File("./temp/" + fileName);
    }

    /**
     * Delete file from temporary directory
     *
     * @param fileName String
     * @return int - Execution Code
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    public int deleteTemporaryFile(String fileName){
        try{
            java.io.File file = new java.io.File("./temp/" + fileName);
            if(file.delete()){
                return 0;
            } else {
                return -1;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -999;
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package encryptiondecryption;
import java.io.*;

/**
 *
 * @author Spencer
 */
public class EncryptionDecryption_1
{
    /**
     * @param args the command line arguments
     * @throws java.io.FileNotFoundException
     */
    public static void main(String[] args) throws IOException
    {
        String fileName = "demoFile";   //name for the file
        int key = 46421;                 //the value used for shifting letters and positions of letters
        int key2 = 36789;
        //due to the positional swapping, there are some failing keys with some data loss
        //there are obvious problems with this approach, but I spent far too much
        //time and must keep it due to sunk cost falacy, and it makes hundreds of more options.
        
        String encryptedFile;           //the name for the encrypted version
        String decryptedFile;           //the name for the decrypted version
        
        //if the file exists let it be and use it, if it doesn't make one
        try
        {
            DataInputStream demoFile = new DataInputStream(
                new FileInputStream(fileName));
            //close the file
            demoFile.close();
        }
        catch(FileNotFoundException ex)
        {
            //open a dataOutputStream and make up some data
            DataOutputStream demoFile = new DataOutputStream(
                    new FileOutputStream(fileName));
            demoFile.writeUTF(
                    "This message is completely readable.");
            demoFile.writeUTF(
                    " I'm going to write eloquent words, and you shall be reading them.");
            //close the file
            demoFile.close();
        }
        
        //show the file currently
        System.out.println("This is what the file looks like:");
        printFile(fileName);
        
        //encrypt the file
        encryptedFile = encryptFile(fileName, key);
        
        //try to view the encryted file
        System.out.println("\n\nThis is what it looks like encrypted:");
        printFile(encryptedFile);
        
        //decode the file with the wrong key
        System.out.println("\n\nThis is what it looks like decrypted with the wrong key:");
        decryptedFile = decryptFile(encryptedFile, 16);
        printFile(decryptedFile);
        
        //decode the file with the correct key
        System.out.println("\n\nThis is what it looks like decrypted with the correct key:");
        decryptedFile = decryptFile(encryptedFile, key);
        printFile(decryptedFile);
        
        //encrypt the file again
        encryptedFile = encryptFile("Encrypted " + fileName, key2);
        
        //try to view the encryted file
        System.out.println("\n\nThis is what it looks like encrypted twice:");
        printFile(encryptedFile);
        
        //decode the file with the correct keys
        System.out.println("\n\nThis is what it looks like decrypted twice with the correct keys:");
        decryptedFile = decryptFile(encryptedFile, key2);
        decryptedFile = decryptFile(decryptedFile, key);
        printFile(decryptedFile);
        
        //print my name
        System.out.println("\n\nProgram by Spencer Curtis");
    }
    /**
     * Encrypts a file based on a key, this shuffles the order of the letters 
     * as well as their value. This hopefully would make it pretty hard to guess, 
     * especially if you didn't know how the two were correlated to the key.
     * @param fileName name of file to be encrypted as a string.
     * @param encryptKey password used for encryption as an int.
     * @return name of the new file as a String.
     * @throws FileNotFoundException
     * @throws IOException 
     */
    public static String encryptFile(String fileName, int encryptKey) throws FileNotFoundException, IOException
    {
        String inputString;         //String for reading from file
        String outputString;        //String for printing to file
        
        //Gives it a basic name
        String newFileName = "Encrypted " + fileName;
        
        //open the input file
        DataInputStream inputFile = new DataInputStream(
                new FileInputStream(fileName));
        
        //create the output file
        DataOutputStream outputFile = new DataOutputStream(
                new FileOutputStream(newFileName));
        
        //while loop making sure all of the file is read
        while (inputFile.available() > 0)
        {
            //get the next line as UTF-8
            inputString = inputFile.readUTF();
            outputString = "";
            
            //for loop which encrypts the line
            for (int i, j = 0,  //i controls the index, j is incremented
                //cut and chunk determine how far it shuffles numbers
                //its similar to making an array of the strings chars
                //then reading it along the wrong axis
                //I couldn't get this idea to be perfectly consistent,
                //but I likely went about it wrong
                cut = 1 + encryptKey % 3,   
                chunk = Math.ceilDiv(inputString.length(),cut);
                j < inputString.length(); j++)
            {
                //this is where the input char is determined in order to change their order
                i = (j % cut * chunk) + Math.floorDiv(j, cut);
                
                //this shifts the char by an amount determined via the key and 
                //loops around to remain as a utf character and make
                //it really hard to figure out a common offset
                outputString += (char)((inputString.charAt(i % inputString.length())
                        + encryptKey) % 255);
                
                //I set i to loop around the file's length,
                //this makes fail states continue with some data loss
                //it could alternatively could throw an exception.
            }
            
            //add the line to the new file
            outputFile.writeUTF(outputString);
        }
        
        //close files and return name
        inputFile.close();
        outputFile.close();
        return newFileName;
    }
    /**
     * Undoes the encryption on a file via a key. Very similar to the decrypt, 
     * but some important method changes to make it work
     * @param fileName name of file to be decrypted as a string.
     * @param encryptKey password used for decryption as an int.
     * @return name of the new file as a String.
     * @throws FileNotFoundException
     * @throws IOException 
     */
    public static String decryptFile(String fileName, int encryptKey) throws FileNotFoundException, IOException
    {
        String inputString;         //String for reading from file
        String outputString;        //String for printing to file
        
        //gives it a basic name
        String newFileName = "Decrypted " + fileName;
        
        //opens the file to be decrypted
        DataInputStream inputFile = new DataInputStream(
                new FileInputStream(fileName));

        //creates the file to write out to.
        DataOutputStream outputFile = new DataOutputStream(
                new FileOutputStream(newFileName));

        //while loop making sure all of the file is read
        while (inputFile.available() > 0)
        {
            //get the next line as UTF-8
            inputString = inputFile.readUTF();
            outputString = "";

            //for loop which encrypts the line
            for (int i, j = 0, 
                cut = 1 + encryptKey % 3,   //does the same mapping as the encryption
                chunk = Math.ceilDiv(inputString.length(),cut);
                j < inputString.length(); j++)
            {
                //does the position swapping, but in reverse based on key
                i = j % chunk * cut + Math.floorDiv(j, chunk);

                //reads through the values and subtracts the key, looping around
                //and clamping it between 0 - 255 with an additional modulo
                outputString += (char)((inputString.charAt(i%inputString.length()) 
                        - encryptKey % 255 + 255) % 255);
            }

            //write the latest line to the file
            outputFile.writeUTF(outputString);
        }

        //close the files and return the new name
        inputFile.close();
        outputFile.close();
        return newFileName;
    }
    
    /**
     * Simple method for printing the observed contents of a file
     * @param fileName name of file as a String.
     * @throws FileNotFoundException
     * @throws IOException 
     */
    public static void printFile(String fileName) throws FileNotFoundException, IOException
    {
        try 
        {
            //open the file to be read
            DataInputStream inputFile = new DataInputStream(
                    new FileInputStream(fileName));

            //keep reading as long as there is data
            while (inputFile.available() > 0)
                System.out.print(inputFile.readUTF());

            //close the file
            inputFile.close();
        }
        catch (FileNotFoundException ex)
        {
            throw new IOException("You're file wasn't found, try checking your spelling");
        }
    }
}

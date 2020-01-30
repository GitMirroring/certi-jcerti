package certi.rti1516e.impl;

import hla.rti1516e.exceptions.RTIinternalError;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class RTIExecutor {
//    private static RTIExecutor RTI_EXECUTOR = new RTIExecutor();
//    private static boolean rti_running;
    private Process rtig_process;

//    public RTIExecutor(){
//        rti_running = false;
//    }

    /*
     * Check if there is a rtig process already launched
     */
    public boolean isRunning() {
        try {
            String process;
            // getRuntime: Returns the runtime object associated with the current Java application.
            // exec: Executes the specified string command in a separate process.
            // When using '|' (pipe) we need to indicate the shell
            String[] cmd = {"/bin/sh","-c", "ps -ax | grep rtig | grep -v grep"} ;
            Process p = Runtime.getRuntime().exec(cmd);

            BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));

            if ((process = input.readLine()) != null) {
                    System.out.println(process);
                    input.close();
                    return true;
            }
            input.close();
    } catch (Exception err) {
            err.printStackTrace();

    }
        return false;
    }

    /**
     * Check if CERTI_HOST is loaclhost or not
     */
    public void checkHost() throws Exception {
        // Request to launch a local RTI.
        // Check for a compatible CERTI_HOST environment variable.
        String certiHost = System.getenv("CERTI_HOST");
        if (certiHost != null
                && !certiHost.equals("localhost")
                && !certiHost.equals("127.0.0.1"))
        {
            throw new Exception("Error in RTIG execution. The environment variable CERTI_HOST, which has value: "
            + certiHost + ", is neither localhost nor 127.0.0.1. We cannot launch an RTI at that address. ");
        }
    }

    public void executeRTIG() throws RTIinternalError {
        try {
            checkHost();
        } catch (Exception e){
            e.printStackTrace();
        }

        if(isRunning()) {
             System.out.println("Expected to launch a new RTIG, but one is running already. We will use this one. To launch a new RTIG with the test, kill the process before launch the test.");
        } else {
            ProcessBuilder processBuilder =  new ProcessBuilder();
            processBuilder.command("rtig");
            try{
                rtig_process = processBuilder.start();
            } catch (Exception e){
                throw new RTIinternalError("Error in RTIG execution");
            }
        }
    }

    public  void killRTIG() {
        if(rtig_process != null ){
            rtig_process.destroy();
        } else {
            System.out.println("The rtig cannot be killed by this federate since it did not created it.");
        }
    }
}

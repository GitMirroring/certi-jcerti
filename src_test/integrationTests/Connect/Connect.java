package integrationTests.Connect;

import certi.rti1516e.impl.CertiRtiAmbassador;
import certi.rti1516e.impl.RTIExecutor;
import hla.rti1516e.CallbackModel;
import hla.rti1516e.RtiFactory;
import hla.rti1516e.RtiFactoryFactory;
import integrationTests.MyFederateAmbassador;

import java.util.logging.Logger;


public class Connect {

    private final static Logger LOGGER = Logger.getLogger(Connect.class.getName());
    CertiRtiAmbassador rtia;
    MyFederateAmbassador mya;
    RTIExecutor rtiExecutor;

    /**
     *  Test the connection service
     *  Succeed if connection went well
     *  Fail if an error occurs
     */
    public static void main(String[] args) {
        System.out.println("Integration test - Connect");
        Connect connectTest = new Connect();
        connectTest.executeRTIG();
        try {
            RtiFactory factory = RtiFactoryFactory.getRtiFactory();
            connectTest.rtia = (CertiRtiAmbassador) factory.getRtiAmbassador();
            connectTest.mya = new MyFederateAmbassador();
            connectTest.rtia.connect(connectTest.mya, CallbackModel.HLA_IMMEDIATE);
            LOGGER.info("Connexion to the RTIG worked well");
            LOGGER.info("*********** TEST SUCCEED ************");
        } catch (Exception e){
            e.printStackTrace();
            LOGGER.severe("*********** TEST FAILED ************");
        } finally {
            connectTest.killConnectionAndKillRTIG();
        }
    }

    ///////////////////////////////////////////////////////////////////////////////
    ///////////////////////// Functionnalities used ///////////////////////////////
    ///////////////////////////////////////////////////////////////////////////////

    /**
     * Lauch the RTIG
     */
   public void executeRTIG() {
       rtiExecutor = new RTIExecutor();
        try {
            rtiExecutor.executeRTIG();
        } catch (Exception e){
            e.printStackTrace();
        }
   }

    /**
     * End correctly the rtia and rtig
     */
   public void killConnectionAndKillRTIG(){
       try{
           rtia.disconnect();
           rtiExecutor.killRTIG();
       } catch (Exception e){
           e.printStackTrace();
       }

   }

}

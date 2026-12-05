package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;

import javax.naming.ldap.Control;

public class RunExampleCommand extends Command{
    private final Controller controlller;
    private boolean executed=false;

    public RunExampleCommand(String key, String description, Controller controlller) {
        super(key, description);
        this.controlller = controlller;
    }

    @Override
    public void execute() {
        if(executed){
            System.out.println("This example has already been executed");
            return;
        }
        executed = true;
        try{
            controlller.allStep();
        }catch(MyException | InterruptedException e){
            System.out.println("Error: " + e.getMessage());
        }
    }
}

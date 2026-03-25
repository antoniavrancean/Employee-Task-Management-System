package dataAccess;

import dataModel.Employee;
import dataModel.Task;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskRepository {
    private static final String FILE_PATH = "tasks_data.ser";

    public void save(Map<Employee, List<Task>> data){
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))){
            oos.writeObject(data);
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public Map<Employee, List<Task>> load(){
        File file = new File(FILE_PATH);
        if(!file.exists()){
            return new HashMap<>();
        }
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))){
            return (Map<Employee, List<Task>>) ois.readObject();
        } catch (IOException | ClassNotFoundException e){
            e.printStackTrace();
            return new HashMap<>();
        }
    }

}

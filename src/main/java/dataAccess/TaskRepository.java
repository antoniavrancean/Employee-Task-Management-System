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
        try{
            FileOutputStream fileOutputStream = new FileOutputStream(FILE_PATH);
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
            objectOutputStream.writeObject(data);
            objectOutputStream.flush();
            objectOutputStream.close();
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public Map<Employee, List<Task>> load(){
        File file = new File(FILE_PATH);
        if(!file.exists()){
            return new HashMap<>();
        }
        try{
            FileInputStream fileInputStream = new FileInputStream(FILE_PATH);
            ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
            Map<Employee, List<Task>> data = (Map<Employee, List<Task>>) objectInputStream.readObject();
            objectInputStream.close();
            return data;
        } catch (IOException | ClassNotFoundException e){
            e.printStackTrace();
            return new HashMap<>();
        }
    }

}

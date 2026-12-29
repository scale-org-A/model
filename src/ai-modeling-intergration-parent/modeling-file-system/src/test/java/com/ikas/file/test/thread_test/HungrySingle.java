package com.ikas.file.test.thread_test;

public class HungrySingle {

    public final static HungrySingle INSTANCE = new HungrySingle();
    
    private HungrySingle(){}
    
    public static HungrySingle getInstance(){
        return INSTANCE;
    }


    public void setName(String name){
        System.out.println("-------------> " + name + ":" + Thread.currentThread().getName());
    }
}

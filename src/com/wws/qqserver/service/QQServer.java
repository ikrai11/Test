package com.wws.qqserver.service;

import com.wws.qqcommon.Message;
import com.wws.qqcommon.MessageType;
import com.wws.qqcommon.User;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

/**
 * @author wws
 * @date 2023/1/17 14:27
 * @description 服务端
 * 这是服务器，在监听9999，等待客户端的连接，并保持通信
 */
public class QQServer {

    private ServerSocket ss=null;

    //创建一个集合，存放多个用户，如果是这些用户登录，就认为是合法的
    private static HashMap<String , User> validUsers=new HashMap<>();
    static {//初始化合法用户
        validUsers.put("100",new User("100","123456"));
        validUsers.put("101",new User("101","123456"));
        validUsers.put("102",new User("102","123456"));
        validUsers.put("小王子",new User("小王子","123456"));
        validUsers.put("小红",new User("小红","123456"));
    }
    //验证用户是否有效的方法
    private boolean checkUser(String userId,String passwd){
        User u=validUsers.get(userId);//根据userId获取用户
        if (u==null){//说明userId不存在
            return false;
        }
        if (!u.getPasswd().equals(passwd)){//说明密码错误
            return false;
        }
        return true;
    }
    public QQServer(){
        //端口可以写在配置文件
        try {
            ss=new ServerSocket(9999);
            System.out.println("服务端启动成功，监听9999端口");
            while (true){
                Socket socket=ss.accept();
                ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
                ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                User u= (User) ois.readObject();
                //创建一个Message对象，准备回复客户端
                Message message = new Message();
                if (checkUser(u.getUserId(),u.getPasswd())){
                    message.setMesType(MessageType.MESSAGE_LOGIN_SUCCEED);
                    //将message对象回复给客户端
                    oos.writeObject(message);
                    //创建一个线程，和客户端保持通信
                    ServerConnectClientThread serverConnectClientThread =
                            new ServerConnectClientThread(socket,u.getUserId());
                    serverConnectClientThread.start();//启动线程
                    //将该线程放入集合中
                    ManageClientThreads.addClientThread(u.getUserId(),serverConnectClientThread);
                }else {//登陆失败
                    System.out.println("用户"+u.getUserId()+"登录失败");
                    message.setMesType(MessageType.MESSAGE_LOGIN_FAIL);
                    oos.writeObject(message);
                    socket.close();//关闭连接
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            //关闭服务端
            try {
                ss.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

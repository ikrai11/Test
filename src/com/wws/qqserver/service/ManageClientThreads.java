package com.wws.qqserver.service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * @author wws
 * @date 2023/1/17 15:24
 * @description 管理客户端线程的类
 */

public class ManageClientThreads extends Thread{
    //创建一个集合，用于存储多个线程信息
    //key:用户id
    //value:线程
    private static Map<String,ServerConnectClientThread> clientThreadsMap=new HashMap<>();
    //添加线程到集合
    public static void addClientThread(String userId,ServerConnectClientThread serverConnectClientThread){
        clientThreadsMap.put(userId,serverConnectClientThread);
    }

    public static Map<String, ServerConnectClientThread> getClientThreadsMap() {
        return clientThreadsMap;
    }

    //根据userId获取线程
    public static ServerConnectClientThread getServerConnectClientThread(String userId){
        return clientThreadsMap.get(userId);
    }
    //根据userId移除线程
    public static void removeClientThread(String userId){
        clientThreadsMap.remove(userId);
    }

    //编写方法，返回在线用户列表
    public static String getOnline() {
        StringBuilder onlineUserList = new StringBuilder();
        // 直接遍历 clientThreadsMap 的键集合
        for (String userId : clientThreadsMap.keySet()) {
            onlineUserList.append(userId).append(" ");
        }
        // 去掉最后一个多余的空格
        if (onlineUserList.length() > 0) {
            onlineUserList.setLength(onlineUserList.length() - 1);
        }
        return onlineUserList.toString();
    }
    
}

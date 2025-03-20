package com.team04.midproject.client.service;

import model.Admin;
import model.User;
import service.DataListener;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Used for updating other clients that data regarding the gear listing or rental records
 * has been changed (concurrency)
 *
 * These methods are called after:
 * - A gear listing has been added, edited, deleted, or if its availability status has been updated
 * - A rental has been accepted, cancelled, marked as complete by the admin
 * - A rental has been made by a client, thus making it unavailable (1 stock only per gear listing)
 */
public class DataListenerImpl extends UnicastRemoteObject implements DataListener {

    protected DataListenerImpl() throws RemoteException {
    }

    @Override
    public void rentalDataUpdated() throws RemoteException {

    }

    @Override
    public void gearListingDataUpdated() throws RemoteException {

    }

    @Override
    public void userLogin(User user) throws RemoteException {

    }

    @Override
    public void adminLogin(Admin admin) throws RemoteException {

    }
}

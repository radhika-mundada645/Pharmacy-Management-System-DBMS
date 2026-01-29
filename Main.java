package Mini_project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;
import javax.swing.*;
import java.awt.*;


public class Main {

    public static void main(String[] args) throws Exception {
        // Setup DB connection first
        Class.forName("com.mysql.cj.jdbc.Driver");
        final Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/project", "root", "Swara@1810");
        System.out.println("Connection Established Successfully!");

        // Shared Scanner for entire app
        final Scanner sc = new Scanner(System.in);

        // Instantiate domain objects
        final Customer c = new Customer();
        final Supplier sp = new Supplier();
        final Medicine m = new Medicine();
        final MedicineCategory mc = new MedicineCategory();
        final Stock s = new Stock();
        final Sales sl = new Sales();
        final Payment p = new Payment();
        final Employee e = new Employee();
        final purchase_order po = new purchase_order();
        final Login log = new Login();

        // Shared state
        final boolean[] employeeLoggedIn = {false};
        final String[] userRole = {""};

        // Build GUI on EDT
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pharmacy Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout(10, 10));

            JLabel title = new JLabel("Pharmacy Management System", SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 24));
            title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            frame.add(title, BorderLayout.NORTH);

            JPanel grid = new JPanel(new GridLayout(6, 2, 12, 12));
            grid.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

            JButton btnLogin = new JButton("Employee Login");
            JButton btnCustomerReg = new JButton("Customer Registration (Employee only)");
            JButton btnSupplier = new JButton("Supplier Operations (Employee only)");
            JButton btnMedicine = new JButton("Medicine Operations (Employee only)");
            JButton btnCategory = new JButton("Category Operations (Employee only)");
            JButton btnStock = new JButton("Stock Operations (Employee only)");
            JButton btnSales = new JButton("Sales Operations (Employee only)");
            JButton btnPayment = new JButton("Payment Operations (Employee only)");
            JButton btnPurchase = new JButton("Purchase Order (Employee only)");
            JButton btnReports = new JButton("Reports / Analytics (Employee only)");
            JButton btnLogout = new JButton("Logout");
            JButton btnExit = new JButton("Exit");

            grid.add(btnLogin);
            grid.add(btnCustomerReg);
            grid.add(btnSupplier);
            grid.add(btnMedicine);
            grid.add(btnCategory);
            grid.add(btnStock);
            grid.add(btnSales);
            grid.add(btnPayment);
            grid.add(btnPurchase);
            grid.add(btnReports);
            grid.add(btnLogout);
            grid.add(btnExit);

            frame.add(grid, BorderLayout.CENTER);

            // Helper to run console methods in background so GUI stays responsive
            java.util.function.BiConsumer<Runnable, String> runInBackground = (runnable, label) -> {
                new Thread(() -> {
                    try {
                        runnable.run();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(frame, "Error while running " + label + ": " + ex.getMessage())
                        );
                    }
                }, label + "-thread").start();
            };

            // LOGIN
            btnLogin.addActionListener(ev -> runInBackground.accept(() -> {
                try {
                    boolean ok = log.verifyLogin(con);
                    if (ok) {
                        employeeLoggedIn[0] = true;
                        userRole[0] = "EMPLOYEE";
                        JOptionPane.showMessageDialog(frame, "✅ Employee login successful!");
                    } else {
                        JOptionPane.showMessageDialog(frame, "❌ Login failed!");
                    }
                } catch (Exception e1) {
                    JOptionPane.showMessageDialog(frame, "Login error: " + e1.getMessage());
                }
            }, "Login"));

            // CUSTOMER REGISTRATION
            btnCustomerReg.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                runInBackground.accept(() -> {
					try {
						c.insertNewCustomer(con, sc);
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}, "CustomerRegistration");
            });

            // SUPPLIER MENU POPUP
            btnSupplier.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Supplier Operations", new String[]{
                        "Insert Supplier", "Search Supplier", "Update Supplier", "Delete Supplier"
                }, new Runnable[]{
                        () -> {
							try {
								sp.insertNewSupplier(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sp.searchSupplier(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sp.updateSupplier(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sp.deleteSupplier(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						}
                });
            });

            // MEDICINE MENU POPUP
            btnMedicine.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Medicine Operations", new String[]{
                        "Add Medicine", "Search Medicine", "Update Medicine", "Delete Medicine",
                        "Show Below Reorder", "Show Expiring Soon"
                }, new Runnable[]{
                        () -> {
							try {
								m.addMedicine(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								m.searchMedicine(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								m.updateMedicine(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								m.deleteMedicine(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								m.medicineBelowReorderLevel(con);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> m.getExpiringMedicines(con, sc)
                });
            });

            // CATEGORY MENU POPUP
            btnCategory.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Category Operations", new String[]{
                        "Add Category", "Search Category", "Update Category", "Delete Category", "Count By Category"
                }, new Runnable[]{
                        () -> {
							try {
								mc.addCategory(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								mc.searchCategory(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								mc.updateCategory(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								mc.deleteCategory(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> mc.countByCategory(con, sc)
                });
            });

            // STOCK MENU POPUP
            btnStock.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Stock Operations", new String[]{
                        "Add / Update Stock", "Delete Stock", "View all Stock details"
                }, new Runnable[]{
                        () -> {
							try {
								s.addStock(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								s.deleteStock(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> s.showFullStockDetails(con)
                });
            });

            // SALES MENU POPUP
            btnSales.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Sales Operations", new String[]{
                        "Insert Sale", "Search Sale", "Update Sale", "Delete Sale",
                        "Show Medicines Sold by Employee", "Daily Sales Summary"
                }, new Runnable[]{
                        () -> {
							try {
								sl.insertNewSale(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sl.searchSale(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sl.updateSale(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sl.deleteSale(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sl.showMedicinesSoldByEmployee(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> sl.showDailySalesSummary(con, sc)
                });
            });

            // PAYMENT MENU POPUP
            btnPayment.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Payment Operations", new String[]{
                        "Insert Payment", "View by Sales ID"
                }, new Runnable[]{
                        () -> {
							try {
								p.insertNewPayment(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								p.viewPaymentBySalesId(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						}
                });
            });

            // PURCHASE MENU POPUP
            btnPurchase.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Purchase Operations", new String[]{
                        "Place Order", "View All Orders", "Update Order", "Orders By Employee", "Unconfirmed Orders"
                }, new Runnable[]{
                        () -> {
							try {
								po.insertPurchaseOrder(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								po.viewPurchaseOrders(con);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								po.updatePurchaseOrder(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								po.showOrdersByEmployee(con, sc);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								po.showUnconfirmedOrders(con);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						}
                });
            });

            // REPORTS MENU POPUP
            btnReports.addActionListener(ev -> {
                if (!employeeLoggedIn[0]) {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Employee login required.");
                    return;
                }
                openPopup("Reports / Analytics", new String[]{
                        "Top Customer", "Highest Selling Medicine", "Supplier with Most Medicines", "View All Payments"
                }, new Runnable[]{
                        () -> {
							try {
								po.getTopCustomer(con);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								sl.highestSellingMedicine(con);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> {
							try {
								po.supplierWithMostMedicine(con);
							} catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						},
                        () -> log.ManagerPaymentView(con, sc)
                });
            });

            // LOGOUT
            btnLogout.addActionListener(ev -> {
                employeeLoggedIn[0] = false;
                userRole[0] = "";
                JOptionPane.showMessageDialog(frame, "You have been logged out successfully.");
            });

            // EXIT
            btnExit.addActionListener(ev -> {
                try {
                    con.close();
                    sc.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                System.exit(0);
            });

            frame.setVisible(true);
        });
    }

    // ------------------ GENERIC POPUP CREATOR ------------------
    private static void openPopup(String title, String[] labels, Runnable[] actions) {
        JFrame popup = new JFrame(title);
        popup.setSize(400, 300);
        popup.setLayout(new GridLayout(labels.length + 1, 1, 10, 10));
        popup.setLocationRelativeTo(null);
        for (int i = 0; i < labels.length; i++) {
            JButton b = new JButton(labels[i]);
            int finalI = i;
            b.addActionListener(e -> new Thread(() -> {
                try {
                    actions[finalI].run();
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(popup, "Error: " + ex.getMessage()));
                }
            }).start());
            popup.add(b);
        }
        JButton exit = new JButton("Close");
        exit.addActionListener(e -> popup.dispose());
        popup.add(exit);
        popup.setVisible(true);
    }
}
//public class Main {
//
//    public static void main(String[] args) throws Exception {
//        // Setup DB connection first
//        Class.forName("com.mysql.cj.jdbc.Driver");
//        final Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/project", "root", "Swara@1810");
//        System.out.println("Connection Established Successfully!");
//
//        // Instantiate domain objects
//        final Customer c = new Customer();
//        final Supplier sp = new Supplier();
//        final Medicine m = new Medicine();
//        final MedicineCategory mc = new MedicineCategory();
//        final Stock s = new Stock();
//        final Sales sl = new Sales();
//        final Payment p = new Payment();
//        final Employee e = new Employee();
//        final purchase_order po = new purchase_order();
//        final Login log = new Login();
//
//        // Shared state
//        final boolean[] employeeLoggedIn = {false};
//        final boolean[] customerLoggedIn = {false};
//        final String[] userRole = {""};
//
//        // Build GUI on EDT
//        SwingUtilities.invokeLater(() -> {
//            JFrame frame = new JFrame("Pharmacy Management System");
//            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//            frame.setSize(900, 600);
//            frame.setLocationRelativeTo(null);
//            frame.setLayout(new BorderLayout(10, 10));
//
//            JLabel title = new JLabel("Pharmacy Management System", SwingConstants.CENTER);
//            title.setFont(new Font("SansSerif", Font.BOLD, 24));
//            title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//            frame.add(title, BorderLayout.NORTH);
//
//            JPanel grid = new JPanel(new GridLayout(6, 2, 12, 12));
//            grid.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
//
//            JButton btnLogin = new JButton("Employee Login");
//            JButton btnCustomerReg = new JButton("Customer Registration (Employee only)");
//            JButton btnSupplier = new JButton("Supplier Operations (Employee only)");
//            JButton btnMedicine = new JButton("Medicine Operations (Employee only)");
//            JButton btnCategory = new JButton("Category Operations (Employee only)");
//            JButton btnStock = new JButton("Stock Operations (Employee only)");
//            JButton btnSales = new JButton("Sales Operations (Employee only)");
//            JButton btnPayment = new JButton("Payment Operations (Employee only)");
//            JButton btnPurchase = new JButton("Purchase Order (Employee only)");
//            JButton btnReports = new JButton("Reports / Analytics (Employee only)");
//            JButton btnLogout = new JButton("Logout");
//            JButton btnExit = new JButton("Exit");
//
//            grid.add(btnLogin);
//            grid.add(btnCustomerReg);
//            grid.add(btnSupplier);
//            grid.add(btnMedicine);
//            grid.add(btnCategory);
//            grid.add(btnStock);
//            grid.add(btnSales);
//            grid.add(btnPayment);
//            grid.add(btnPurchase);
//            grid.add(btnReports);
//            grid.add(btnLogout);
//            grid.add(btnExit);
//
//            frame.add(grid, BorderLayout.CENTER);
//
//            // Helper to run console methods in background so GUI stays responsive
//            java.util.function.BiConsumer<Runnable, String> runInBackground = (runnable, label) -> {
//                new Thread(() -> {
//                    try {
//                        runnable.run();
//                    } catch (Exception ex) {
//                        ex.printStackTrace();
//                        SwingUtilities.invokeLater(() ->
//                                JOptionPane.showMessageDialog(frame, "Error while running " + label + ": " + ex.getMessage())
//                        );
//                    }
//                }, label + "-thread").start();
//            };
//
//            // LOGIN
//            btnLogin.addActionListener(ev -> runInBackground.accept(() -> {
//                try {
//                    boolean ok = log.verifyLogin(con);
//                    if (ok) {
//                        employeeLoggedIn[0] = true;
//                        JOptionPane.showMessageDialog(frame, "Employee login successful!");
//                    } else {
//                        JOptionPane.showMessageDialog(frame, "Login failed!");
//                    }
//                } catch (Exception e1) {
//                    JOptionPane.showMessageDialog(frame, "Login error: " + e1.getMessage());
//                }
//            }, "Login"));
//
//            // CUSTOMER REGISTRATION
//            btnCustomerReg.addActionListener(ev -> {
//                if (!employeeLoggedIn[0]) {
//                    JOptionPane.showMessageDialog(frame, "Employee login required!");
//                    return;
//                }
//                runInBackground.accept(() -> {
//					try {
//						c.insertNewCustomer(con, new Scanner(System.in));
//					} catch (SQLException e1) {
//						// TODO Auto-generated catch block
//						e1.printStackTrace();
//					}
//				}, "CustomerRegistration");
//            });
//
//            // SUPPLIER MENU POPUP
//            btnSupplier.addActionListener(ev -> openPopup("Supplier Operations", new String[]{
//                    "Insert Supplier", "Search Supplier", "Update Supplier", "Delete Supplier"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							sp.insertNewSupplier(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sp.searchSupplier(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sp.updateSupplier(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sp.deleteSupplier(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					}
//            }));
//
//            // MEDICINE MENU POPUP
//            btnMedicine.addActionListener(ev -> openPopup("Medicine Operations", new String[]{
//                    "Add Medicine", "Search Medicine", "Update Medicine", "Delete Medicine",
//                    "Show Below Reorder", "Show Expiring Soon"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							m.addMedicine(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							m.searchMedicine(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							m.updateMedicine(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							m.deleteMedicine(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							m.medicineBelowReorderLevel(con);
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> m.getExpiringMedicines(con, new Scanner(System.in))
//            }));
//
//            // CATEGORY MENU POPUP
//            btnCategory.addActionListener(ev -> openPopup("Category Operations", new String[]{
//                    "Add Category", "Search Category", "Update Category", "Delete Category", "Count By Category"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							mc.addCategory(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							mc.searchCategory(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							mc.updateCategory(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							mc.deleteCategory(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> mc.countByCategory(con, new Scanner(System.in))
//            }));
//
//            // STOCK MENU POPUP
//            btnStock.addActionListener(ev -> openPopup("Stock Operations", new String[]{
//                    "Add / Update Stock", "Delete Stock", "View Full Stock Details"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							s.addStock(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							s.deleteStock(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> s.showFullStockDetails(con)
//            }));
//
//            // SALES MENU POPUP
//            btnSales.addActionListener(ev -> openPopup("Sales Operations", new String[]{
//                    "Insert Sale", "Search Sale", "Update Sale", "Delete Sale",
//                    "Show Medicines Sold by Employee", "Daily Sales Summary"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							sl.insertNewSale(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sl.searchSale(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sl.updateSale(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sl.deleteSale(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sl.showMedicinesSoldByEmployee(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> sl.showDailySalesSummary(con, new Scanner(System.in))
//            }));
//
//            // PAYMENT MENU POPUP
//            btnPayment.addActionListener(ev -> openPopup("Payment Operations", new String[]{
//                    "Insert Payment", "View by Sales ID"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							p.insertNewPayment(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							p.viewPaymentBySalesId(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					}
//            }));
//
//            // PURCHASE MENU POPUP
//            btnPurchase.addActionListener(ev -> openPopup("Purchase Operations", new String[]{
//                    "Place Order", "View All Orders", "Update Order", "Orders By Employee", "Unconfirmed Orders"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							po.insertPurchaseOrder(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							po.viewPurchaseOrders(con);
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							po.updatePurchaseOrder(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							po.showOrdersByEmployee(con, new Scanner(System.in));
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							po.showUnconfirmedOrders(con);
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					}
//            }));
//
//            // REPORTS MENU POPUP
//            btnReports.addActionListener(ev -> openPopup("Reports / Analytics", new String[]{
//                    "Top Customer", "Highest Selling Medicine", "Supplier with Most Medicines", "View All Payments"
//            }, new Runnable[]{
//                    () -> {
//						try {
//							po.getTopCustomer(con);
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							sl.highestSellingMedicine(con);
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> {
//						try {
//							po.supplierWithMostMedicine(con);
//						} catch (SQLException e1) {
//							// TODO Auto-generated catch block
//							e1.printStackTrace();
//						}
//					},
//                    () -> log.ManagerPaymentView(con, new Scanner(System.in))
//            }));
//
//            // LOGOUT
//            btnLogout.addActionListener(ev -> {
//                employeeLoggedIn[0] = false;
//                JOptionPane.showMessageDialog(frame, "Logged out successfully!");
//            });
//
//            // EXIT
//            btnExit.addActionListener(ev -> {
//                try { con.close(); } catch (SQLException ex) { ex.printStackTrace(); }
//                System.exit(0);
//            });
//
//            frame.setVisible(true);
//        });
//    }
//
//    // ------------------ GENERIC POPUP CREATOR ------------------
//    private static void openPopup(String title, String[] labels, Runnable[] actions) {
//        JFrame popup = new JFrame(title);
//        popup.setSize(400, 300);
//        popup.setLayout(new GridLayout(labels.length + 1, 1, 10, 10));
//        popup.setLocationRelativeTo(null);
//        for (int i = 0; i < labels.length; i++) {
//            JButton b = new JButton(labels[i]);
//            int finalI = i;
//            b.addActionListener(e -> new Thread(() -> {
//                try {
//                    actions[finalI].run();
//                } catch (Exception ex) {
//                    SwingUtilities.invokeLater(() ->
//                            JOptionPane.showMessageDialog(popup, "Error: " + ex.getMessage()));
//                }
//            }).start());
//            popup.add(b);
//        }
//        JButton exit = new JButton("Close");
//        exit.addActionListener(e -> popup.dispose());
//        popup.add(exit);
//        popup.setVisible(true);
//    }
//}
package AppLogic;

import AppData.User;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Leaderboard manages user rankings based on Level (primary) and Points (secondary).
 * Shows competitive ranking between users with visual indicators.
 */
public class Leaderboard {
    
    private List<User> rankedUsers;
    private static final int TOP_RANKERS_TO_SHOW = 10; // Max users to display
    private boolean debugMode = false; // إضافة وضع التصحيح
    
    /**
     * Initializes leaderboard with an initial list of ALL users (Real + Default).
     * @param allRegisteredUsers The list of all users registered in the system.
     */
    public Leaderboard(List<User> allRegisteredUsers) {
        this.rankedUsers = new ArrayList<>();
        
        // 1. ✅ إضافة المستخدمين المسجلين (بدون تاريخ)
        if (allRegisteredUsers != null) {
            for (User user : allRegisteredUsers) {
                User cleanUser = new User(user.getName(), user.getFamilyMembers());
                cleanUser.setPoints(user.getPoints());
                cleanUser.setLevel(user.getLevel());
                
                 if (user.getBadges() != null) {
                    for (String badge : user.getBadges()) {
                        cleanUser.addBadge(badge);
                    }
                }
                
                this.rankedUsers.add(cleanUser);
          
            }
          }
       }
    
    /**
     * Creates default users to make the leaderboard more engaging.
     */
    private void initializeDefaultUsers() {
        List<User> defaultUsers = new ArrayList<>();
        addDefaultUser(defaultUsers, "Eco Warrior", 4, 550, 5);
        addDefaultUser(defaultUsers, "Green Savior", 3, 480, 4);
        addDefaultUser(defaultUsers, "Water Master", 4, 320, 4);
        addDefaultUser(defaultUsers, "Energy Saver", 2, 400, 3);
        addDefaultUser(defaultUsers, "Sustainable Life", 5, 250, 3);
        addDefaultUser(defaultUsers, "Eco Beginner", 3, 200, 2);
        addDefaultUser(defaultUsers, "Conscious Consumer", 2, 100, 1);
        
        for (User defaultUser : defaultUsers) {
            boolean exists = false;
            for (User existingUser : this.rankedUsers) {
                if (existingUser.getName().equalsIgnoreCase(defaultUser.getName())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                // ✅ تأكد من عدم إضافة التاريخ للمستخدمين الافتراضيين
                User cleanDefaultUser = new User(defaultUser.getName(), defaultUser.getFamilyMembers());
                cleanDefaultUser.setPoints(defaultUser.getPoints());
                cleanDefaultUser.setLevel(defaultUser.getLevel());
                
                // نسخ البادجات فقط
                for (String badge : defaultUser.getBadges()) {
                    cleanDefaultUser.addBadge(badge);
                }
                
                this.rankedUsers.add(cleanDefaultUser);
            }
        }
    }
    
    /**
     * Helper method to create a default user with badges.
     */
    private void addDefaultUser(List<User> list, String name, int familyMembers, int points, int level) {
        User user = new User(name, familyMembers);
        user.setPoints(points);
        user.setLevel(level);
        
        if (points >= 100) user.addBadge("Consistent Logger");
        if (points >= 200) user.addBadge("Water Saver");
        if (points >= 300) user.addBadge("Energy Saver");
        if (points >= 400) user.addBadge("Eco Champion");
        
        list.add(user);
    }
    
    /**
     * Updates or adds a user to the leaderboard.
     */
    public void update(User realUser) {
        if (realUser == null) {
            return;
        }
        
        // 1. ✅ تحميل المستخدمين للـ Leaderboard فقط (بدون تاريخ)
        List<User> allUsersForLeaderboard = DataManager.loadAllUsers(); 
        this.rankedUsers = new ArrayList<>(allUsersForLeaderboard);
        
        // 2. ✅ تحديث بيانات المستخدم الحالي في الـ Leaderboard
        boolean userExists = false;
        for (User boardUser : this.rankedUsers) {
            if (boardUser.getName().equalsIgnoreCase(realUser.getName())) {
                // تحديث النقاط والمستوى فقط
                boardUser.setPoints(realUser.getPoints());
                boardUser.setLevel(realUser.getLevel());
                boardUser.setFamilyMembers(realUser.getFamilyMembers());
                
                // تحديث البادجات - استخدام clearBadges() بدل getBadges().clear()
                boardUser.clearBadges();
                if (realUser.getBadges() != null) {
                    for (String badge : realUser.getBadges()) {
                        boardUser.addBadge(badge);
                    }
                }
                
                userExists = true;
                break;
            }
        }
        
        // 3. إذا لم يوجد المستخدم، نضيفه كـ مستخدم جديد
        if (!userExists) {
            User newUser = new User(realUser.getName(), realUser.getFamilyMembers());
            newUser.setPoints(realUser.getPoints());
            newUser.setLevel(realUser.getLevel());
            if (realUser.getBadges() != null) {
                for (String badge : realUser.getBadges()) {
                    newUser.addBadge(badge);
                }
            }
            this.rankedUsers.add(newUser);
        }
        
        // 4. إضافة المستخدمين الافتراضيين
        initializeDefaultUsers();
        
        // 5. إعادة الترتيب
        sortLeaderboard();
    }
    
    /**
     * Copies data from source user to target user (for leaderboard).
     */
    private void updateUserFromSource(User target, User source) {
        target.setPoints(source.getPoints());
        target.setLevel(source.getLevel());
        target.setFamilyMembers(source.getFamilyMembers());
        
        // استخدام clearBadges() بدل getBadges().clear()
        target.clearBadges();
        if (source.getBadges() != null) {
            for (String badge : source.getBadges()) {
                target.addBadge(badge);
            }
        }
    }
    
    /**
     * Sorts the leaderboard by Level (descending), then by Points (descending).
     */
    private void sortLeaderboard() {
        rankedUsers.sort(new Comparator<User>() {
            @Override
            public int compare(User u1, User u2) {
                // 1. مقارنة بالمستوى (تنازلي)
                int levelCompare = Integer.compare(u2.getLevel(), u1.getLevel());
                if (levelCompare != 0) {
                    return levelCompare;
                }
                
                // 2. إذا كان المستوى متساوي، قارن بالنقاط (تنازلي)
                int pointsCompare = Integer.compare(u2.getPoints(), u1.getPoints());
                if (pointsCompare != 0) {
                    return pointsCompare;
                }
                
                // 3. إذا كانت النقاط متساوية، قارن بالاسم (تصاعدي)
                return u1.getName().compareToIgnoreCase(u2.getName());
            }
        });
        
        // ✅ إزالة رسائل التصحيح المزعجة إلا إذا كنا في وضع التصحيح
        if (debugMode) {
            System.out.println("\n📊 === LEADERBOARD SORTING ===");
            System.out.println("Total users: " + rankedUsers.size());
            System.out.println("Top 10:");
            for (int i = 0; i < Math.min(10, rankedUsers.size()); i++) {
                User u = rankedUsers.get(i);
                System.out.printf("  #%d: %s - Level:%d, Points:%d%n", 
                    i+1, u.getName(), u.getLevel(), u.getPoints());
            }
            System.out.println("============================\n");
        }
    }
    
    /**
     * Displays the leaderboard with current user highlighted.
     */
    public void show(User currentUser) {
        if (rankedUsers.isEmpty()) {
            System.out.println("\n📭 Leaderboard is empty. Add users first!");
            return;
        }
        
        // ✅ تأكيد الترتيب
        sortLeaderboard();
        
        System.out.println("\n" + "=".repeat(70));
        System.out.println("                 🏆 ECO TRACKER LEADERBOARD 🏆");
        System.out.println("=".repeat(70));
        System.out.printf("%-5s %-25s %10s %12s %12s%n", 
            "Rank", "Name", "Points", "Level", "Family");
        System.out.println("-".repeat(70));
        
        int displayCount = Math.min(rankedUsers.size(), TOP_RANKERS_TO_SHOW);
        String currentUserName = (currentUser != null) ? currentUser.getName() : "";
        
        for (int i = 0; i < displayCount; i++) {
            User user = rankedUsers.get(i);
            String rankDisplay = getRankDisplay(i + 1);
            
            String displayName = truncateName(user.getName(), 23);
            if (user.getName().equalsIgnoreCase(currentUserName)) {
                displayName = "👉 " + displayName + " (YOU)";
            }
            
            // تحديد لون الرتبة
            String rankColor = "";
            if (i == 0) rankColor = "\u001B[33m"; // أصفر للرتبة الأولى
            else if (i == 1) rankColor = "\u001B[37m"; // فضي للثانية
            else if (i == 2) rankColor = "\u001B[91m"; // برونزي للثالثة
            
            System.out.printf("%-5s %-30s %8d pts %8s %12d%n",
                rankColor + rankDisplay + "\u001B[0m",
                displayName,
                user.getPoints(),
                "Level " + user.getLevel(),
                user.getFamilyMembers());
        }
        
        // إظهار مكان المستخدم الحالي إذا لم يكن في الـ TOP 10
        showCurrentUserPosition(currentUser);
        
        System.out.println("=".repeat(70));
        System.out.println("💡 Tip: Level up by earning more points through sustainable actions!");
        System.out.println("=".repeat(70));
    }
    
    /**
     * Gets the visual display for a rank.
     */
    private String getRankDisplay(int rank) {
        switch (rank) {
            case 1: return "🥇";
            case 2: return "🥈";
            case 3: return "🥉";
            default: return String.format("#%d", rank);
        }
    }
    
    /**
     * Shows current user's position if not in top 10.
     */
    private void showCurrentUserPosition(User currentUser) {
        if (currentUser == null) return;
        
        String currentUserName = currentUser.getName();
        int userRank = getUserRank(currentUserName);
        
        if (userRank > 0) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("👤 YOUR POSITION IN LEADERBOARD:");
            System.out.printf("   Current Rank: #%d of %d users%n", userRank, rankedUsers.size());
            System.out.printf("   Points: %d | Level: %d%n", currentUser.getPoints(), currentUser.getLevel());
            
            // إذا كان خارج الـ TOP 10
            if (userRank > TOP_RANKERS_TO_SHOW) {
                User tenthUser = getUserByRank(TOP_RANKERS_TO_SHOW);
                if (tenthUser != null) {
                    int pointsNeeded = 0;
                    
                    if (tenthUser.getLevel() > currentUser.getLevel()) {
                        System.out.printf("   📈 Need Level %d (currently %d) to reach Top 10%n", 
                            tenthUser.getLevel(), currentUser.getLevel());
                    } else if (tenthUser.getLevel() == currentUser.getLevel()) {
                        pointsNeeded = tenthUser.getPoints() - currentUser.getPoints() + 1;
                        if (pointsNeeded > 0) {
                            System.out.printf("   📈 Need %d more points to reach rank #10%n", pointsNeeded);
                        }
                    }
                }
            } else {
                // إذا كان داخل الـ TOP 10
                System.out.println("   🎉 You're in the TOP 10!");
                
                if (userRank > 1) {
                    User userAbove = getUserByRank(userRank - 1);
                    if (userAbove != null) {
                        if (userAbove.getLevel() > currentUser.getLevel()) {
                            System.out.printf("   📊 Need Level %d to reach rank #%d%n", 
                                userAbove.getLevel(), userRank - 1);
                        } else {
                            int pointsNeeded = userAbove.getPoints() - currentUser.getPoints() + 1;
                            if (pointsNeeded > 0) {
                                System.out.printf("   📊 Need %d points to reach rank #%d%n", 
                                    pointsNeeded, userRank - 1);
                            }
                        }
                    }
                }
            }
            System.out.println("-".repeat(50));
        } else {
            System.out.println("\n⚠️ You are not on the leaderboard yet!");
        }
    }
    
    /**
     * Truncates long names for display.
     */
    private String truncateName(String name, int maxLength) {
        if (name.length() <= maxLength) {
            return name;
        }
        return name.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Gets user's rank by name.
     */
    public int getUserRank(String userName) {
        if (userName == null || userName.isEmpty()) return -1;
        
        for (int i = 0; i < rankedUsers.size(); i++) {
            if (rankedUsers.get(i).getName().equalsIgnoreCase(userName)) {
                return i + 1;
            }
        }
        return -1;
    }
    
    /**
     * Gets user by rank.
     */
    public User getUserByRank(int rank) {
        if (rank < 1 || rank > rankedUsers.size()) {
            return null;
        }
        return rankedUsers.get(rank - 1);
    }
    
    /**
     * Shows detailed progress for current user.
     */
    public void showUserProgress(User currentUser) {
        if (currentUser == null) return;
        
        int userRank = getUserRank(currentUser.getName());
        if (userRank <= 0) {
            System.out.println("⚠️ You're not on the leaderboard yet!");
            return;
        }
        
        System.out.println("\n📊 DETAILED LEADERBOARD PROGRESS:");
        System.out.println("-".repeat(50));
        System.out.printf("Your Rank: #%d of %d users%n", userRank, rankedUsers.size());
        System.out.printf("Points: %d | Level: %d%n", currentUser.getPoints(), currentUser.getLevel());
        
        // إظهار التقدم
        if (userRank > 1) {
            User aboveUser = getUserByRank(userRank - 1);
            if (aboveUser != null) {
                System.out.println("\n📈 TO MOVE UP:");
                if (aboveUser.getLevel() > currentUser.getLevel()) {
                    System.out.printf("   Reach Level %d to pass %s%n", 
                        aboveUser.getLevel(), aboveUser.getName());
                } else {
                    int pointsNeeded = aboveUser.getPoints() - currentUser.getPoints() + 1;
                    if (pointsNeeded > 0) {
                        System.out.printf("   Need %d points to pass %s%n", 
                            pointsNeeded, aboveUser.getName());
                    }
                }
            }
        }
        
        if (userRank < rankedUsers.size()) {
            User belowUser = getUserByRank(userRank + 1);
            if (belowUser != null) {
                System.out.println("\n🛡️ YOUR LEAD:");
                if (currentUser.getLevel() > belowUser.getLevel()) {
                    System.out.printf("   Ahead of %s by %d level(s)%n", 
                        belowUser.getName(), currentUser.getLevel() - belowUser.getLevel());
                } else {
                    int pointsAhead = currentUser.getPoints() - belowUser.getPoints();
                    if (pointsAhead > 0) {
                        System.out.printf("   Ahead of %s by %d points%n", 
                            belowUser.getName(), pointsAhead);
                    }
                }
            }
        }
        
        System.out.println("-".repeat(50));
    }

    /**
     * Gets the top N users.
     */
    public List<User> getTopUsers(int count) {
        sortLeaderboard();
        count = Math.min(count, rankedUsers.size());
        return new ArrayList<>(rankedUsers.subList(0, count));
    }
    
    /**
     * Gets total number of users on leaderboard.
     */
    public int getUserCount() {
        return rankedUsers.size();
    }
    
    /**
     * Direct method to add a new user to leaderboard.
     */
    public void addNewUser(User newUser) {
        if (newUser == null) return;
        
        // Check if user already exists
        for (User existingUser : rankedUsers) {
            if (existingUser.getName().equalsIgnoreCase(newUser.getName())) {
                if (debugMode) System.out.println("⚠️ User already exists: " + newUser.getName());
                updateUserFromSource(existingUser, newUser);
                sortLeaderboard();
                return;
            }
        }
        
        // Add new user
        User userToAdd = new User(newUser.getName(), newUser.getFamilyMembers());
        userToAdd.setPoints(newUser.getPoints());
        userToAdd.setLevel(newUser.getLevel());
        
        if (newUser.getBadges() != null) {
            for (String badge : newUser.getBadges()) {
                userToAdd.addBadge(badge);
            }
        }
        
        rankedUsers.add(userToAdd);
        sortLeaderboard();
        if (debugMode) System.out.println("✅ Added new user to leaderboard: " + newUser.getName());
    }
    
    /**
     * Enable/disable debug messages
     */
    public void setDebugMode(boolean debug) {
        this.debugMode = debug;
    }
}
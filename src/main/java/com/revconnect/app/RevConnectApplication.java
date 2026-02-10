package com.revconnect.app;

import com.revconnect.dao.*;
import com.revconnect.model.*;
import com.revconnect.service.*;

import java.util.Scanner;

public class RevConnectApplication {

    // ========= DAOs =========
    private static final CommentDao commentDao = new CommentDao();
    private static final PostDao postDao = new PostDao();
    private static final ConnectionDao connectionDao = new ConnectionDao();
    private static final FeedDao feedDao = new FeedDao();

    // ========= SERVICES =========
    private static final AuthService authService = new AuthService();
    private static final ProfileService profileService = new ProfileService();
    private static final PostService postService = new PostService();
    private static final LikeService likeService = new LikeService();
    private static final FollowService followService = new FollowService();

    private static final NotificationService notificationService =
            new NotificationService();

    private static final BlockService blockService =
            new BlockService();

    private static final CommentService commentService =
            new CommentService(
                    commentDao,
                    notificationService,
                    postDao,
                    blockService
            );

    private static final ConnectionService connectionService =
            new ConnectionService(
                    connectionDao,
                    notificationService,
                    blockService
            );

    private static final FeedService feedService =
            new FeedService(feedDao);

    private static final Scanner scanner = new Scanner(System.in);




    public static void main(String[] args) {

        while (true) {
            System.out.println("\n=== RevConnect ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleRegister();
                    break;
                case "2":
                    handleLogin();
                    break;
                case "3":
                    System.out.println("Exiting RevConnect. Goodbye!");
                    System.exit(0);
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void handleRegister() {
        try {
            System.out.print("Email: ");
            String email = scanner.nextLine();

            System.out.print("Username: ");
            String username = scanner.nextLine();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            System.out.print("Role (PERSONAL / CREATOR / BUSINESS): ");
            String role = scanner.nextLine().toUpperCase();

            authService.register(email, username, password, role);
            System.out.println("Registration successful!");

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void handleLogin() {
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            User user = authService.login(username, password);
            System.out.println("Login successful! Welcome " + user.getUsername());

            int unread = notificationService.getUnreadCount(user.getUserId());
            System.out.println("🔔 You have " + unread + " unread notifications");

            profileMenu(user);

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    // ================= PROFILE MENU =================

    private static void profileMenu(User user) {

        while (true) {
            System.out.println("\n=== User Menu ===");
//            System.out.println("1. View My Profile");
            System.out.println("2. Create / Edit My Profile");
            System.out.println("3. Create Post");
            System.out.println("4. View My Posts");
            System.out.println("5. Edit Post");
            System.out.println("6. Delete Post");
            System.out.println("7. Like a Post");
            System.out.println("8. Unlike a Post");
            System.out.println("9. Comment on a Post");
            System.out.println("10. View Comments on a Post");
            System.out.println("11. Delete My Comment");
            System.out.println("12. Logout");
            System.out.println("13. Send Connection Request");
            System.out.println("14. View Pending Connection Requests");
            System.out.println("15. Accept Connection Request");
            System.out.println("16. Reject Connection Request");
            System.out.println("17. View My Connections");
            System.out.println("18. Follow a User");
            System.out.println("19. Unfollow a User");
            System.out.println("20. View My Followers");
            System.out.println("21. View Who I Follow");
            System.out.println("22. View My Feed");
            System.out.println("23. Search Posts by Hashtag");
            System.out.println("24. View Trending Hashtags");
            System.out.println("25. View Notifications");
            System.out.println("26. Mark All Notifications as Read");
            System.out.println("27. Search Users");
            System.out.println("28. View User Profile");
            System.out.println("29. Block User");
            System.out.println("30. Unblock User");
            System.out.println("31. Remove a Connection");
            System.out.println("32. Share a Post");
            if (!user.getRole().equals("PERSONAL")) {
                System.out.println("33. Create Promotional Post");
            }
            System.out.println("34. Reply to a Comment (Business/Creator)");

            System.out.println("35. View Post Analytics");
            System.out.println("36. Pin a post to profile");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": viewMyProfile(user); break;
                case "2": createOrEditProfile(user); break;
                case "3": createPost(user); break;
                case "4": viewMyPosts(user); break;
                case "5": editPost(user); break;
                case "6": deletePost(user); break;
                case "7": likePost(user); break;
                case "8": unlikePost(user); break;
                case "9": commentOnPost(user); break;
                case "10": viewComments(); break;
                case "11": deleteComment(user); break;

                case "13": sendConnectionRequest(user); break;
                case "14": viewPendingRequests(user); break;
                case "15": acceptConnection(); break;
                case "16": rejectConnection(); break;
                case "17": viewConnections(user); break;
                case "18": followUser(user); break;
                case "19": unfollowUser(user); break;
                case "20": viewFollowers(user); break;
                case "21": viewFollowing(user); break;
                case "22": viewFeed(user); break;
                case "23": searchByHashtag(user); break;
                case "24": viewTrendingHashtags(); break;
                case "25": viewNotifications(user); break;
                case "26": markNotificationsAsRead(user); break;
                case "27": searchUsers(user); break;
                case "28": viewOtherUserProfile(user); break;
                case "29": blockUser(user); break;
                case "30": unblockUser(user); break;
                case "31": removeConnection(user); break;
                case "32" : sharePost(user); break;

                case "33":
                    createPromotionalPost(user);
                    break;

                case "34": replyToComment(user); break;
                case "35":
                viewPostAnalytics(user);
                break;
                case "36" : pinPost(user);
                break;


                case "12":
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void likePost(User user) {
        try {
            System.out.print("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine());

            likeService.likePost(user.getUserId(), postId);

            System.out.println("Post liked successfully");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void unlikePost(User user) {
        try {
            System.out.print("Enter Post ID to unlike: ");
            int postId = Integer.parseInt(scanner.nextLine());

            likeService.unlikePost(postId, user.getUserId());
            System.out.println("Post unliked successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void commentOnPost(User user) {
        try {
            System.out.print("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter comment: ");
            String text = scanner.nextLine();

            commentService.addComment(user.getUserId(), postId, text);

            System.out.println("Comment added successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void viewComments() {
        try {
            System.out.print("Enter Post ID to view comments: ");
            int postId = Integer.parseInt(scanner.nextLine());

            var comments = commentService.getCommentsByPost(postId);

            if (comments.isEmpty()) {
                System.out.println("No comments found.");
                return;
            }

            System.out.println("\n--- Comments ---");
            for (Comment c : comments) {
                System.out.println("Comment ID: " + c.getCommentId());
                System.out.println("User ID: " + c.getUserId());
                System.out.println("Text: " + c.getCommentText());
                System.out.println("Time: " + c.getCommentedAt());
                System.out.println("----------------------");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deleteComment(User user) {
        try {
            System.out.print("Enter Comment ID to delete: ");
            int commentId = Integer.parseInt(scanner.nextLine());

            commentService.deleteComment(commentId, user.getUserId());
            System.out.println("Comment deleted successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }



    private static void createPost(User user) {
        try {
            Post post = new Post();
            post.setUserId(user.getUserId());

            System.out.print("Post content: ");
            post.setContent(scanner.nextLine());

            System.out.print("Hashtags (comma separated, optional): ");
            post.setHashtags(scanner.nextLine());

            postService.createPost(post);
            System.out.println("Post created successfully.");

        } catch (Exception e) {
            System.out.println("Failed to create post: " + e.getMessage());
        }
    }

    private static void viewMyPosts(User user) {
        try {
            var posts = postService.getMyPosts(user.getUserId());

            if (posts.isEmpty()) {
                System.out.println("No posts found.");
                return;
            }

            System.out.println("\n--- My Posts ---");
            for (Post post : posts) {

                // 📌 PINNED INDICATOR (THIS WAS MISSING)
                if (post.isPinned()) {
                    System.out.println("📌 PINNED POST");
                }

                System.out.println("Post ID: " + post.getPostId());
                System.out.println("Content: " + post.getContent());
                System.out.println("Hashtags: " + post.getHashtags());
                System.out.println("Created At: " + post.getCreatedAt());
                System.out.println("-----------------------");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void editPost(User user) {
        try {
            System.out.print("Enter Post ID to edit: ");
            int postId = Integer.parseInt(scanner.nextLine());

            System.out.print("New content: ");
            String content = scanner.nextLine();

            System.out.print("New hashtags: ");
            String hashtags = scanner.nextLine();

            Post post = new Post();
            post.setPostId(postId);
            post.setUserId(user.getUserId());
            post.setContent(content);
            post.setHashtags(hashtags);

            postService.updatePost(post);
            System.out.println("Post updated successfully.");

        } catch (Exception e) {
            System.out.println("Failed to update post: " + e.getMessage());
        }
    }

    private static void deletePost(User user) {
        try {
            System.out.print("Enter Post ID to delete: ");
            int postId = Integer.parseInt(scanner.nextLine());

            postService.deletePost(postId, user.getUserId());
            System.out.println("Post deleted successfully.");

        } catch (Exception e) {
            System.out.println("Failed to delete post: " + e.getMessage());
        }
    }



    private static void viewMyProfile(User user) {
        try {
            Profile profile = profileService.viewProfile(user.getUserId(),user.getUserId());

            if (profile == null) {
                System.out.println("Profile not created yet.");
                return;
            }

            displayProfile(profile);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void createOrEditProfile(User user) {
        try {
            // ✅ SAFE fetch (NO exception)
            Profile existingProfile =
                    profileService.getProfileIfExists(user.getUserId());

            Profile profile = new Profile();
            profile.setUserId(user.getUserId());

            System.out.print("Name: ");
            String name = scanner.nextLine();
            profile.setName(
                    name.isBlank() && existingProfile != null
                            ? existingProfile.getName()
                            : name
            );

            System.out.print("Bio: ");
            String bio = scanner.nextLine();
            profile.setBio(
                    bio.isBlank() && existingProfile != null
                            ? existingProfile.getBio()
                            : bio
            );

            System.out.print("Location: ");
            String location = scanner.nextLine();
            profile.setLocation(
                    location.isBlank() && existingProfile != null
                            ? existingProfile.getLocation()
                            : location
            );

            System.out.print("Website: ");
            String website = scanner.nextLine();
            profile.setWebsite(
                    website.isBlank() && existingProfile != null
                            ? existingProfile.getWebsite()
                            : website
            );

            System.out.print("Profile Picture Path: ");
            String pic = scanner.nextLine();
            profile.setProfilePic(
                    pic.isBlank() && existingProfile != null
                            ? existingProfile.getProfilePic()
                            : pic
            );

            if (!user.getRole().equals("PERSONAL")) {

                System.out.print("Category/Industry: ");
                String category = scanner.nextLine();
                profile.setCategory(
                        category.isBlank() && existingProfile != null
                                ? existingProfile.getCategory()
                                : category
                );

                System.out.print("Contact Info: ");
                String contact = scanner.nextLine();
                profile.setContactInfo(
                        contact.isBlank() && existingProfile != null
                                ? existingProfile.getContactInfo()
                                : contact
                );

                System.out.print("Business Address: ");
                String address = scanner.nextLine();
                profile.setBusinessAddress(
                        address.isBlank() && existingProfile != null
                                ? existingProfile.getBusinessAddress()
                                : address
                );

                System.out.print("Social / External Links: ");
                String links = scanner.nextLine();
                profile.setSocialLinks(
                        links.isBlank() && existingProfile != null
                                ? existingProfile.getSocialLinks()
                                : links
                );

                if (user.getRole().equals("BUSINESS")) {
                    System.out.print("Business Hours: ");
                    String hours = scanner.nextLine();
                    profile.setBusinessHours(
                            hours.isBlank() && existingProfile != null
                                    ? existingProfile.getBusinessHours()
                                    : hours
                    );
                }
            }

            // ✅ THIS WILL NOW INSERT OR UPDATE CORRECTLY
            profileService.createOrUpdateProfile(profile);

            System.out.println("Profile saved successfully.");

        } catch (Exception e) {
            System.out.println("Failed to save profile: " + e.getMessage());
        }
    }

    private static void displayProfile(Profile profile) {
        System.out.println("\n--- Profile Details ---");
        System.out.println("Name: " + profile.getName());
        System.out.println("Bio: " + profile.getBio());
        System.out.println("Location: " + profile.getLocation());
        System.out.println("Website: " + profile.getWebsite());
        System.out.println("Profile Pic: " + profile.getProfilePic());
        System.out.println("Category: " + profile.getCategory());
        System.out.println("Contact Info: " + profile.getContactInfo());
        System.out.println("Business Hours: " + profile.getBusinessHours());
    }

    private static void sendConnectionRequest(User user) {
        try {
            System.out.print("Enter User ID to connect with: ");
            int receiverId = Integer.parseInt(scanner.nextLine());

            connectionService.sendConnectionRequest(user.getUserId(), receiverId);
            System.out.println("Connection request sent.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewPendingRequests(User user) {
        try {
            var requests = connectionService.getPendingRequests(user.getUserId());

            if (requests.isEmpty()) {
                System.out.println("No pending requests.");
                return;
            }

            System.out.println("\n--- Pending Requests ---");
            for (var r : requests) {
                System.out.println("Request ID: " + r.getConnectionId()
                        + " | From User ID: " + r.getSenderId());
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void acceptConnection() {
        try {
            System.out.print("Enter Connection Request ID to accept: ");
            int id = Integer.parseInt(scanner.nextLine());

            connectionService.acceptRequest(id);
            System.out.println("Connection accepted.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void rejectConnection() {
        try {
            System.out.print("Enter Connection Request ID to reject: ");
            int id = Integer.parseInt(scanner.nextLine());

            connectionService.rejectRequest(id);
            System.out.println("Connection rejected.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewConnections(User user) {
        try {
            var connections = connectionService.getConnections(user.getUserId());

            if (connections.isEmpty()) {
                System.out.println("No connections yet.");
                return;
            }

            System.out.println("\n--- My Connections ---");
            for (var c : connections) {
                int otherUser = c.getSenderId() == user.getUserId()
                        ? c.getReceiverId()
                        : c.getSenderId();

                System.out.println("Connected with User ID: " + otherUser);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void followUser(User user) {
        try {
            System.out.print("Enter User ID to follow: ");
            int id = Integer.parseInt(scanner.nextLine());

            followService.followUser(user.getUserId(), id);
            System.out.println("Now following user.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void unfollowUser(User user) {
        try {
            System.out.print("Enter User ID to unfollow: ");
            int id = Integer.parseInt(scanner.nextLine());

            followService.unfollowUser(user.getUserId(), id);
            System.out.println("Unfollowed successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewFollowers(User user) {
        try {
            var followers = followService.getFollowers(user.getUserId());

            if (followers.isEmpty()) {
                System.out.println("No followers.");
                return;
            }

            System.out.println("\n--- Followers ---");
            for (var f : followers) {
                System.out.println("Follower User ID: " + f.getFollowerId());
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewFollowing(User user) {
        try {
            var following = followService.getFollowing(user.getUserId());

            if (following.isEmpty()) {
                System.out.println("Not following anyone.");
                return;
            }

            System.out.println("\n--- Following ---");
            for (var f : following) {
                System.out.println("Following User ID: " + f.getFollowingId());
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewFeed(User user) {
        try {
            var posts = feedService.getFeed(user.getUserId());

            if (posts.isEmpty()) {
                System.out.println("Your feed is empty.");
                return;
            }

            System.out.println("\n--- My Feed ---");

            for (Post post : posts) {

                System.out.println("Post ID: " + post.getPostId());

                // 🔁 SHARED POST
                if (post.getOriginalPostId() != null) {
                    System.out.println("🔁 Shared Post");
                    System.out.println("Shared by User ID: " + post.getUserId());
                    System.out.println("Original User ID: " + post.getOriginalUserId());
                    System.out.println("Original Post ID: " + post.getOriginalPostId());
                }
                // 📝 NORMAL POST
                else {
                    System.out.println("Content: " + post.getContent());
                    System.out.println("Hashtags: " + post.getHashtags());
                }

                System.out.println("Created At: " + post.getCreatedAt());
                System.out.println("----------------------------");
            }

        } catch (Exception e) {
            System.out.println("Error loading feed: " + e.getMessage());
        }
    }

    private static void searchByHashtag(User user) {
        try {
            System.out.print("Enter hashtag (without #): ");
            String hashtag = scanner.nextLine();

            var posts =
                    feedService.searchByHashtag(hashtag, user.getUserId());

            if (posts.isEmpty()) {
                System.out.println("No posts found for this hashtag.");
                return;
            }

            System.out.println("\n--- Search Results ---");
            for (var p : posts) {
                System.out.println("Post ID: " + p.getPostId());
                System.out.println("User ID: " + p.getUserId());
                System.out.println("Content: " + p.getContent());
                System.out.println("Hashtags: " + p.getHashtags());
                System.out.println("----------------------");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void viewTrendingHashtags() {
        try {
            var hashtags = feedService.getTrendingHashtags();

            if (hashtags.isEmpty()) {
                System.out.println("No trending hashtags yet.");
                return;
            }

            System.out.println("\n--- Trending Hashtags ---");
            for (String tag : hashtags) {
                System.out.println(tag);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewNotifications(User user) {
        try {
            var notifications = notificationService.getNotifications(user.getUserId());

            if (notifications.isEmpty()) {
                System.out.println("No notifications yet.");
                return;
            }

            System.out.println("\n--- Notifications ---");
            for (var n : notifications) {
                System.out.println(
                        "[" + (n.isRead() ? "READ" : "UNREAD") + "] "
                                + n.getType()
                                + " - "
                                + n.getMessage()
                                + " (" + n.getCreatedAt() + ")"
                );
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void markNotificationsAsRead(User user) {
        try {
            notificationService.markAllAsRead(user.getUserId());
            System.out.println("All notifications marked as read.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchUsers(User user) {
        try {
            System.out.print("Enter name or username to search: ");
            String keyword = scanner.nextLine();

            var users = authService.searchUsers(keyword, user.getUserId());

            if (users.isEmpty()) {
                System.out.println("No users found.");
                return;
            }

            System.out.println("\n--- Search Results ---");
            for (var u : users) {
                System.out.println("User ID: " + u.getUserId());
                System.out.println("Username: " + u.getUsername());
                System.out.println("Role: " + u.getRole());
                System.out.println("----------------------");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void viewOtherUserProfile(User user) {
        try {
            System.out.print("Enter User ID to view profile: ");
            int targetUserId = Integer.parseInt(scanner.nextLine());

            Profile profile =
                    profileService.viewProfile(user.getUserId(), targetUserId);

            if (profile == null) {
                System.out.println("This user has not created a profile yet.");
                return;
            }

            displayProfile(profile);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void blockUser(User user) {
        try {
            System.out.print("Enter user ID to block: ");
            int blockedId = Integer.parseInt(scanner.nextLine());

            blockService.blockUser(user.getUserId(), blockedId);
            System.out.println("User blocked successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void unblockUser(User user) {
        try {
            System.out.print("Enter user ID to unblock: ");
            int blockedId = Integer.parseInt(scanner.nextLine());

            blockService.unblockUser(user.getUserId(), blockedId);
            System.out.println("User unblocked successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void removeConnection(User user) {
        try {
            System.out.print("Enter User ID to remove connection: ");
            int otherUserId = Integer.parseInt(scanner.nextLine());

            connectionService.removeConnection(
                    user.getUserId(),
                    otherUserId
            );

            System.out.println("Connection removed successfully (if existed).");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void sharePost(User user) {
        try {
            System.out.print("Enter Post ID to share: ");
            int postId = Integer.parseInt(scanner.nextLine());

            postService.sharePost(user.getUserId(), postId);

            System.out.println("Post shared successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void createPromotionalPost(User user) {
        try {
            if (user.getRole().equals("PERSONAL")) {
                System.out.println("Not allowed");
                return;
            }

            Post post = new Post();
            post.setUserId(user.getUserId());
            post.setPostType("PROMOTIONAL");

            System.out.print("Promotional Content: ");
            post.setContent(scanner.nextLine());

            System.out.print("Hashtags: ");
            post.setHashtags(scanner.nextLine());

            postService.createPost(post);
            System.out.println("Promotional post created.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void replyToComment(User user) {
        try {
            System.out.print("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter Comment ID to reply: ");
            int commentId = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter reply: ");
            String reply = scanner.nextLine();

            commentService.replyToComment(
                    user.getUserId(),
                    postId,
                    commentId,
                    reply
            );

            System.out.println("Reply added successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewPostAnalytics(User user) {
        try {
            System.out.print("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine());

            postService.viewPostAnalytics(postId);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void pinPost(User user) {
        try {
            System.out.print("Enter Post ID to pin: ");
            int postId = Integer.parseInt(scanner.nextLine());

            postService.pinPost(user.getUserId(), postId);
            System.out.println("Post pinned successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }





}

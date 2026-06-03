package com.company.springbootfullsample.runner;

import com.company.springbootfullsample.dto.account.AccountCreateDto;
import com.company.springbootfullsample.dto.card.CardCreateDto;
import com.company.springbootfullsample.dto.permission.PermissionCreateDto;
import com.company.springbootfullsample.dto.permission.PermissionResponseDto;
import com.company.springbootfullsample.dto.profile.UserProfileDto;
import com.company.springbootfullsample.dto.role.RoleCreateDto;
import com.company.springbootfullsample.dto.user.UserRegistrationDto;
import com.company.springbootfullsample.model.enums.AccountType;
import com.company.springbootfullsample.model.enums.CardType;
import com.company.springbootfullsample.model.enums.KycLevel;
import com.company.springbootfullsample.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class DataInitializer implements CommandLineRunner {

    private final PermissionService permissionService;
    private final RoleService roleService;
    private final UserService userService;
    private final ProfileService profileService;
    private final AccountService accountService;
    private final CardService cardService;
    private final KycService kycService;
    private final TransactionService transactionService;

    @Override
    @Transactional
    public void run(String... args) {
        if (permissionService.count() == 0) {
            log.info("🚀 Starting data initialization...");
            initPermissions();
            initRoles();
            initAdminUser();
            initRegularUser();
            log.info("✅ Initial data loaded successfully");
            showAdminProfile();
        }
    }

    // =========================================================================
    // ===================== PERMISSIONS & ROLES (unchanged) ===================
    // =========================================================================

    private void initPermissions() {
        log.info("📋 Creating permissions...");

        permissionService.createPermission(new PermissionCreateDto("CREATE_USER", "Create new users", "USER"));
        permissionService.createPermission(new PermissionCreateDto("READ_USER", "Read user details", "USER"));
        permissionService.createPermission(new PermissionCreateDto("UPDATE_USER", "Update user details", "USER"));
        permissionService.createPermission(new PermissionCreateDto("DELETE_USER", "Delete users", "USER"));

        permissionService.createPermission(new PermissionCreateDto("CREATE_ROLE", "Create new roles", "ROLE"));
        permissionService.createPermission(new PermissionCreateDto("READ_ROLE", "Read role details", "ROLE"));
        permissionService.createPermission(new PermissionCreateDto("UPDATE_ROLE", "Update role details", "ROLE"));
        permissionService.createPermission(new PermissionCreateDto("DELETE_ROLE", "Delete roles", "ROLE"));
        permissionService.createPermission(new PermissionCreateDto("ASSIGN_ROLE", "Assign roles to users", "ROLE"));

        permissionService.createPermission(new PermissionCreateDto("VIEW_AUDIT_LOG", "View audit logs", "ADMIN"));
        permissionService.createPermission(new PermissionCreateDto("SYSTEM_CONFIG", "Configure system settings", "ADMIN"));
        permissionService.createPermission(new PermissionCreateDto("VIEW_PROFILE", "View user profiles", "ADMIN"));
        permissionService.createPermission(new PermissionCreateDto("MANAGE_PERMISSIONS", "Manage permissions", "ADMIN"));

        log.info("✅ All permissions created successfully");
    }

    private void initRoles() {
        log.info("👥 Creating roles...");

        roleService.createRole(new RoleCreateDto("ROLE_SUPER_ADMIN", "Super Administrator - Full system access", 1));
        roleService.createRole(new RoleCreateDto("ROLE_ADMIN", "Administrator - Manage users and roles", 2));
        roleService.createRole(new RoleCreateDto("ROLE_USER", "Regular user - Basic access", 10));
        roleService.createRole(new RoleCreateDto("ROLE_GUEST", "Guest user - Limited access", 20));

        assignPermissionsToRoles();

        log.info("✅ All roles created successfully");
    }

    private void assignPermissionsToRoles() {
        log.info("🔗 Assigning permissions to roles...");

        var createUser  = permissionService.getPermissionByName("CREATE_USER");
        var readUser    = permissionService.getPermissionByName("READ_USER");
        var updateUser  = permissionService.getPermissionByName("UPDATE_USER");
        var deleteUser  = permissionService.getPermissionByName("DELETE_USER");
        var createRole  = permissionService.getPermissionByName("CREATE_ROLE");
        var readRole    = permissionService.getPermissionByName("READ_ROLE");
        var updateRole  = permissionService.getPermissionByName("UPDATE_ROLE");
        var deleteRole  = permissionService.getPermissionByName("DELETE_ROLE");
        var assignRole  = permissionService.getPermissionByName("ASSIGN_ROLE");
        var viewProfile = permissionService.getPermissionByName("VIEW_PROFILE");

        var superAdmin = roleService.getRoleByName("ROLE_SUPER_ADMIN");
        var allPermissionIds = permissionService.getAllPermissions().stream()
                .map(PermissionResponseDto::id)
                .collect(Collectors.toSet());
        roleService.assignPermissionsToRole(superAdmin.id(), new HashSet<>(allPermissionIds));

        var admin = roleService.getRoleByName("ROLE_ADMIN");
        Set<Long> adminPermissionIds = new HashSet<>();
        adminPermissionIds.add(createUser.id());
        adminPermissionIds.add(readUser.id());
        adminPermissionIds.add(updateUser.id());
        adminPermissionIds.add(deleteUser.id());
        adminPermissionIds.add(createRole.id());
        adminPermissionIds.add(readRole.id());
        adminPermissionIds.add(updateRole.id());
        adminPermissionIds.add(deleteRole.id());
        adminPermissionIds.add(assignRole.id());
        adminPermissionIds.add(viewProfile.id());
        roleService.assignPermissionsToRole(admin.id(), adminPermissionIds);

        var user = roleService.getRoleByName("ROLE_USER");
        Set<Long> userPermissionIds = new HashSet<>();
        userPermissionIds.add(readUser.id());
        roleService.assignPermissionsToRole(user.id(), userPermissionIds);

        var guest = roleService.getRoleByName("ROLE_GUEST");
        roleService.assignPermissionsToRole(guest.id(), new HashSet<>());

        log.info("✅ Permissions assigned successfully");
    }

    // =========================================================================
    // ========================== ADMIN USER + BANKING =========================
    // =========================================================================

    private void initAdminUser() {
        log.info("👤 Creating admin user...");

        var superAdminRole = roleService.getRoleByName("ROLE_SUPER_ADMIN");

        var admin = userService.registerUser(new UserRegistrationDto(
                "System",
                "Administrator",
                "admin",
                "admin@example.com",
                "Admin@123",
                "+1234567890",
                "https://example.com/avatars/admin.png"
        ));

        userService.addRoleToUser(admin.id(), superAdminRole.id());

        log.info("✅ Admin user created: username=admin password=Admin@123");

        // ===== Admin Banking Setup =====
        initBankingForUser(admin.id(), "admin");
    }

    // =========================================================================
    // ======================= REGULAR TEST USER ================================
    // =========================================================================

    private void initRegularUser() {
        log.info("👤 Creating regular test user...");

        var userRole = roleService.getRoleByName("ROLE_USER");

        var user = userService.registerUser(new UserRegistrationDto(
                "John",
                "Doe",
                "johndoe",
                "john@example.com",
                "John@1234",
                "+9876543210",
                null
        ));

        userService.addRoleToUser(user.id(), userRole.id());

        log.info("✅ Regular user created: username=johndoe password=John@1234");

        // ===== Regular User Banking Setup =====
        initBankingForUser(user.id(), "johndoe");
    }

    // =========================================================================
    // ========================== BANKING INIT =================================
    // =========================================================================

    private void initBankingForUser(Long userId, String username) {
        log.info("🏦 Setting up banking for user: {}", username);

        try {
            // 1. Create a CHECKING account
            var checking = accountService.createAccount(userId,
                    new AccountCreateDto(AccountType.CHECKING, username + "'s Checking"));

            // 2. Create a SAVINGS account
            var savings = accountService.createAccount(userId,
                    new AccountCreateDto(AccountType.SAVINGS, username + "'s Savings"));

            log.info("   ✅ Accounts created: {} | {}", checking.accountNumber(), savings.accountNumber());

            // 3. Deposit initial balance into checking
            transactionService.deposit(
                    checking.accountNumber(),
                    new BigDecimal("10000000"),
                    "Initial deposit"
            );

            // 4. Deposit initial balance into savings
            transactionService.deposit(
                    savings.accountNumber(),
                    new BigDecimal("5000000"),
                    "Initial savings deposit"
            );

            log.info("   ✅ Initial deposits done");

            // 5. Issue a DEBIT card on checking account
            var debitCard = cardService.issueCard(
                    new CardCreateDto(checking.id(), CardType.DEBIT)
            );

            log.info("   ✅ Debit card issued: {}", debitCard.cardNumber());

            // 6. Submit KYC for user
            kycService.submitKyc(
                    userId,
                    "/docs/" + username + "/national_id.jpg",
                    "/docs/" + username + "/selfie.jpg"
            );

            // 7. Auto-approve KYC for admin, leave pending for regular user
            if ("admin".equals(username)) {
                var kyc = kycService.getKycByUserId(userId);
                kycService.approveKyc(kyc.id(), "system", KycLevel.ENHANCED);
                log.info("   ✅ KYC approved at ENHANCED level");
            } else {
                log.info("   ⏳ KYC submitted and pending review");
            }

            log.info("🏦 Banking setup complete for: {}", username);

        } catch (Exception e) {
            log.warn("⚠️ Banking setup failed for {}: {}", username, e.getMessage());
        }
    }

    // =========================================================================
    // ========================== PROFILE SUMMARY ==============================
    // =========================================================================

    private void showAdminProfile() {
        log.info("📊 Admin Profile Summary:");

        try {
            UserProfileDto adminProfile = profileService.getUserProfileByUsername("admin");

            log.info("   ┌─────────────────────────────────────────");
            log.info("   │ 👤 User: {} {}", adminProfile.firstName(), adminProfile.lastName());
            log.info("   │ 📧 Email: {}", adminProfile.email());
            log.info("   │ 🔑 Username: {}", adminProfile.username());
            log.info("   │ ✅ Email Verified: {}", adminProfile.emailVerified());
            log.info("   │ 🔓 Account Locked: {}", !adminProfile.accountNonLocked());
            log.info("   │ 📅 Created: {}", adminProfile.createdAt());
            log.info("   ├─────────────────────────────────────────");
            log.info("   │ 👥 Roles: {}", adminProfile.roles().size());
            adminProfile.roles().forEach(role ->
                    log.info("   │   • {} (priority: {})", role.name(), role.priority()));
            log.info("   ├─────────────────────────────────────────");
            log.info("   │ 🔐 Permissions: {}", adminProfile.allPermissions().size());
            log.info("   ├─────────────────────────────────────────");
            log.info("   │ 📊 Statistics:");
            log.info("   │   • Total Roles: {}", adminProfile.statistics().totalRoles());
            log.info("   │   • Total Permissions: {}", adminProfile.statistics().totalPermissions());
            log.info("   │   • Password Expired: {}", adminProfile.statistics().isPasswordExpired());
            log.info("   │   • Failed Attempts: {}", adminProfile.statistics().failedAttempts());
            log.info("   └─────────────────────────────────────────");
            log.info("");
            log.info("   🧪 TEST CREDENTIALS:");
            log.info("   ┌─────────────────────────────────────────");
            log.info("   │ Admin  → username: admin    password: Admin@123");
            log.info("   │ User   → username: johndoe  password: John@1234");
            log.info("   └─────────────────────────────────────────");

        } catch (Exception e) {
            log.warn("⚠️ Could not fetch admin profile: {}", e.getMessage());
        }
    }
}
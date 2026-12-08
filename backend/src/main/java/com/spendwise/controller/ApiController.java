package com.spendwise.controller;

import com.spendwise.entity.*;
import com.spendwise.repository.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;

@RestController @RequestMapping("/api")
public class ApiController {
    private final UserRepository users;
    private final TransactionRepository transactions;
    private final BudgetRepository budgets;
    private final SavingsGoalRepository goals;
    private final SubscriptionRepository subscriptions;
    public ApiController(UserRepository users,TransactionRepository transactions,BudgetRepository budgets,SavingsGoalRepository goals,SubscriptionRepository subscriptions){
        this.users=users;this.transactions=transactions;this.budgets=budgets;this.goals=goals;this.subscriptions=subscriptions;
    }
    private Long userId(HttpSession s){
        Object id=s.getAttribute("userId");
        if(id==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please sign in");
        return (Long)id;
    }

    @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP","application","SpendWise");}

    @GetMapping("/transactions")
    public List<Transaction> list(HttpSession s,@RequestParam(required=false) String type,@RequestParam(required=false) String search){
        return transactions.findByUserIdOrderByDateTimeDesc(userId(s)).stream()
            .filter(t -> type==null||type.isBlank()||t.getType().equalsIgnoreCase(type))
            .filter(t -> search==null||search.isBlank()||(
                String.valueOf(t.getMerchant()).toLowerCase().contains(search.toLowerCase())||
                String.valueOf(t.getDescription()).toLowerCase().contains(search.toLowerCase())||
                t.getCategory().toLowerCase().contains(search.toLowerCase())))
            .collect(Collectors.toList());
    }

    @PostMapping("/transactions")
    public Transaction create(@RequestBody TransactionRequest req,HttpSession s){
        if(req.amount()==null||req.amount().compareTo(BigDecimal.ZERO)<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Amount must be positive");
        if(req.externalReference()!=null&&!req.externalReference().isBlank()&&transactions.findByExternalReference(req.externalReference()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"A transaction with this reference already exists");
        Transaction t=new Transaction();
        t.setUserId(userId(s));t.setAmount(req.amount());t.setType(req.type());t.setCategory(req.category());
        t.setMerchant(req.merchant());t.setPaymentMethod(req.paymentMethod());t.setDescription(req.description());
        t.setStatus(req.status()==null?"CONFIRMED":req.status());t.setExternalReference(req.externalReference());
        if(req.dateTime()!=null)t.setDateTime(req.dateTime());
        return transactions.save(t);
    }

    @PutMapping("/transactions/{id}")
    public Transaction update(@PathVariable Long id,@RequestBody TransactionRequest req,HttpSession s){
        Transaction t=transactions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
        if(!t.getUserId().equals(userId(s))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not authorized");
        t.setAmount(req.amount());t.setType(req.type());t.setCategory(req.category());t.setMerchant(req.merchant());
        t.setPaymentMethod(req.paymentMethod());t.setDescription(req.description());
        if(req.dateTime()!=null)t.setDateTime(req.dateTime());
        return transactions.save(t);
    }

    @DeleteMapping("/transactions/{id}")
    public Map<String,String> delete(@PathVariable Long id,HttpSession s){
        Transaction t=transactions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
        if(!t.getUserId().equals(userId(s))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not authorized");
        transactions.delete(t);return Map.of("message","Transaction deleted");
    }

    @GetMapping("/dashboard")
    public Map<String,Object> dashboard(HttpSession s){
        Long uid=userId(s);
        LocalDate today=LocalDate.now();LocalDate start=today.withDayOfMonth(1);
        List<Transaction> month=transactions.findByUserIdAndDateTimeBetween(uid,start.atStartOfDay(),today.plusDays(1).atStartOfDay());
        BigDecimal income=month.stream().filter(t->"INCOME".equalsIgnoreCase(t.getType())).map(Transaction::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal expense=month.stream().filter(t->"EXPENSE".equalsIgnoreCase(t.getType())&&"CONFIRMED".equalsIgnoreCase(t.getStatus())).map(Transaction::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        List<Budget> bs=budgets.findByUserIdAndMonth(uid,YearMonth.now().toString());
        BigDecimal budget=bs.stream().map(Budget::getLimitAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal remaining=budget.subtract(expense);
        BigDecimal savings=income.subtract(expense);
        int remainingDays=Math.max(1,today.lengthOfMonth()-today.getDayOfMonth()+1);
        Map<String,BigDecimal> categories=month.stream().filter(t->"EXPENSE".equalsIgnoreCase(t.getType())).collect(Collectors.groupingBy(Transaction::getCategory,Collectors.reducing(BigDecimal.ZERO,Transaction::getAmount,BigDecimal::add)));
        String topCategory=categories.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("None");
        int score = 60;
        if (budget.signum() > 0) {
            BigDecimal ratio = expense.divide(budget, 4, RoundingMode.HALF_UP);
            score = Math.max(0, Math.min(100, 100 - ratio.multiply(BigDecimal.valueOf(50)).intValue()));
        }
        Map<String,Object> result=new LinkedHashMap<>();
        result.put("income",income);result.put("expenses",expense);result.put("balance",savings);
        result.put("savings",savings);result.put("monthlyBudget",budget);result.put("remainingBudget",remaining);
        result.put("dailyAllowance",remaining.divide(BigDecimal.valueOf(remainingDays),2,RoundingMode.HALF_UP));
        result.put("healthScore",score);result.put("categoryTotals",categories);result.put("topCategory",topCategory);
        result.put("recent",transactions.findByUserIdOrderByDateTimeDesc(uid).stream().limit(8).toList());
        result.put("budgetCount",bs.size());
        return result;
    }

    @GetMapping("/budgets")
    public List<Budget> budgets(HttpSession s,@RequestParam(required=false) String month){return budgets.findByUserIdAndMonth(userId(s),month==null?YearMonth.now().toString():month);}
    @PostMapping("/budgets")
    public Budget saveBudget(@RequestBody Budget b,HttpSession s){b.setUserId(userId(s));if(b.getMonth()==null)b.setMonth(YearMonth.now().toString());return budgets.save(b);}
    @DeleteMapping("/budgets/{id}")
    public Map<String,String> deleteBudget(@PathVariable Long id,HttpSession s){
        Budget b=budgets.findById(id).orElseThrow();if(!b.getUserId().equals(userId(s)))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        budgets.delete(b);return Map.of("message","Budget deleted");
    }

    @GetMapping("/savings-goals") public List<SavingsGoal> savings(HttpSession s){return goals.findByUserId(userId(s));}
    @PostMapping("/savings-goals")
    public SavingsGoal saveGoal(@RequestBody SavingsGoal g,HttpSession s){g.setUserId(userId(s));if(g.getSavedAmount()==null)g.setSavedAmount(BigDecimal.ZERO);return goals.save(g);}
    @PostMapping("/savings-goals/{id}/contribute")
    public SavingsGoal contribute(@PathVariable Long id,@RequestParam BigDecimal amount,HttpSession s){
        SavingsGoal g=goals.findById(id).orElseThrow();if(!g.getUserId().equals(userId(s)))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        g.setSavedAmount(g.getSavedAmount().add(amount));return goals.save(g);
    }

    @PostMapping("/coach")
    public Map<String,Object> coach(@RequestBody CoachRequest req,HttpSession s){
        Map<String,Object> d=dashboard(s);String q=req.question().toLowerCase();
        String answer;
        if(q.contains("spend")&&q.contains("month"))answer="You have spent ₹"+d.get("expenses")+" this month.";
        else if(q.contains("highest")||q.contains("category"))answer="Your highest category is "+d.get("topCategory")+".";
        else if(q.contains("save")||q.contains("remaining budget"))answer="You have ₹"+d.get("remainingBudget")+" remaining in your monthly budget.";
        else answer="I found ₹"+d.get("income")+" in income and ₹"+d.get("expenses")+" in confirmed expenses this month.";
        return Map.of("answer",answer,"data",d);
    }

    @PostMapping("/payments/upi/intents")
    public Map<String,Object> createUpiIntent(@RequestBody UpiRequest req,HttpSession s){
        Long uid=userId(s);
        if(req.amount()==null||req.amount().compareTo(BigDecimal.ZERO)<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Amount must be positive");
        if(req.upiId()==null||!req.upiId().matches("^[A-Za-z0-9._-]{2,}@[A-Za-z]{2,}$")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid UPI ID");
        String ref="SW-"+uid+"-"+System.currentTimeMillis();
        Transaction t=new Transaction();
        t.setUserId(uid);t.setAmount(req.amount());t.setType("EXPENSE");t.setCategory(req.category()==null?"Other":req.category());
        t.setMerchant(req.recipient());t.setPaymentMethod("UPI");t.setStatus("PENDING");t.setExternalReference(ref);
        transactions.save(t);
        String intent="upi://pay?pa="+java.net.URLEncoder.encode(req.upiId(),java.nio.charset.StandardCharsets.UTF_8)
            +"&pn="+java.net.URLEncoder.encode(req.recipient()==null?"SpendWise recipient":req.recipient(),java.nio.charset.StandardCharsets.UTF_8)
            +"&am="+req.amount()+"&cu=INR&tn="+java.net.URLEncoder.encode("SpendWise "+req.category(),java.nio.charset.StandardCharsets.UTF_8)
            +"&tr="+ref;
        return Map.of("mode","DEMO_INTENT","status","PENDING","reference",ref,"intent",intent,"confirmed",false,"message","UPI app launch does not confirm payment. Reconcile through an authorized provider.");
    }

    @PostMapping("/payments/upi/reconcile")
    public Map<String,Object> reconcile(@RequestBody Map<String,String> body,HttpSession s){
        String ref=body.get("reference"); String status=body.get("status");
        if(ref==null||status==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Reference and status are required");
        Transaction t=transactions.findByExternalReference(ref).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found"));
        if(!t.getUserId().equals(userId(s))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not authorized");
        String normalized=status.trim().toUpperCase(Locale.ROOT);
        if(!List.of("SUCCESS","FAILED","CANCELLED","PENDING").contains(normalized)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid payment status");
        t.setStatus("SUCCESS".equals(normalized) ? "CONFIRMED" : normalized);
        transactions.save(t);
        return Map.of("reference",ref,"status",normalized,"confirmed","SUCCESS".equals(normalized));
    }

    @PostMapping("/transactions/{id}/receipt")
    public Map<String,Object> uploadReceipt(@PathVariable Long id,@RequestParam("file") MultipartFile file,HttpSession s){
        Transaction t=transactions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
        if(!t.getUserId().equals(userId(s))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not authorized");
        if(file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Receipt file is required");
        String contentType=file.getContentType();
        if(contentType==null||!(contentType.equals("image/jpeg")||contentType.equals("image/png")||contentType.equals("application/pdf")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only JPG, PNG and PDF receipts are accepted");
        if(file.getSize()>10*1024*1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Receipt exceeds 10 MB");
        try{
            Path dir=Paths.get("./uploads");
            Files.createDirectories(dir);
            String ext=contentType.equals("application/pdf")?".pdf":contentType.equals("image/png")?".png":".jpg";
            Path target=dir.resolve("receipt-"+id+"-"+System.currentTimeMillis()+ext);
            Files.copy(file.getInputStream(),target,StandardCopyOption.REPLACE_EXISTING);
            t.setReceiptPath(target.toString().replace("\\","/"));transactions.save(t);
            return Map.of("receiptPath",t.getReceiptPath(),"message","Receipt uploaded");
        }catch(Exception e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not store receipt");}
    }

    @GetMapping("/subscriptions")
    public List<Subscription> subscriptionList(HttpSession s){
        return subscriptions.findByUserIdOrderByRenewalDateAsc(userId(s));
    }

    @PostMapping("/subscriptions")
    public Subscription createSubscription(@RequestBody Subscription subscription,HttpSession s){
        subscription.setUserId(userId(s));
        if(subscription.getAmount()==null||subscription.getAmount().compareTo(BigDecimal.ZERO)<=0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Subscription amount must be positive");
        if(subscription.getServiceName()==null||subscription.getServiceName().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Service name is required");
        if(subscription.getFrequency()==null||subscription.getFrequency().isBlank()) subscription.setFrequency("MONTHLY");
        if(subscription.getStatus()==null) subscription.setStatus("ACTIVE");
        return subscriptions.save(subscription);
    }

    @PutMapping("/subscriptions/{id}")
    public Subscription updateSubscription(@PathVariable Long id,@RequestBody Subscription updated,HttpSession s){
        Subscription subscription=subscriptions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Subscription not found"));
        if(!subscription.getUserId().equals(userId(s))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not authorized");
        subscription.setServiceName(updated.getServiceName());
        subscription.setAmount(updated.getAmount());
        subscription.setFrequency(updated.getFrequency());
        subscription.setRenewalDate(updated.getRenewalDate());
        subscription.setStatus(updated.getStatus());
        return subscriptions.save(subscription);
    }

    @DeleteMapping("/subscriptions/{id}")
    public Map<String,String> deleteSubscription(@PathVariable Long id,HttpSession s){
        Subscription subscription=subscriptions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Subscription not found"));
        if(!subscription.getUserId().equals(userId(s))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not authorized");
        subscriptions.delete(subscription);
        return Map.of("message","Subscription deleted");
    }
    public record TransactionRequest(BigDecimal amount,String type,String category,String merchant,String paymentMethod,String description,LocalDateTime dateTime,String status,String externalReference){}
    public record CoachRequest(String question){}
    public record UpiRequest(BigDecimal amount,String upiId,String recipient,String category){}
}

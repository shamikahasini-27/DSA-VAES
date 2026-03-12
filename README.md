Visitor Approval Entry System (VAES)

A Data Structures and Algorithms based Console Application developed in Java to manage and control visitor access in residential communities, offices, and institutions.

The system replaces manual visitor registers with a digital approval system where security guards register visitors and tenants approve or deny entry.

Features

Visitor registration at the security gate

Tenant approval or rejection of visitor requests

Pre-approval of visitors by tenants

Absence password verification for trusted visitors

Visitor log management and tracking

Search and sorting of visitor records

Data Structures Used

This project demonstrates the use of several DSA concepts:

Data Structure	Purpose
Singly Linked List	Stores visitor visit logs
Doubly Linked List	Stores pre-approved visitors
Queue	Manages pending approval requests
Priority Queue (Heap)	Handles priority-based approval processing
HashMap	Stores user accounts and absence passwords
Searching & Sorting	Linear Search, Binary Search, Bubble Sort, Selection Sort
Project Modules

Authentication Module

Visitor Registration Module

Approval Management Module

Pre-Approval Module

Absence Password Verification Module

Visitor Log Management Module

System Workflow

Security guard registers a visitor.

Visitor request is sent to the tenant.

Tenant approves or denies the request.

If approved, the visitor is allowed entry.

All visitor records are stored in the system log.

Technologies Used

Java

Data Structures & Algorithms

Console-based User Interface

Project Structure
VAES_DSA.java
│
├── VisitNode (Visitor Data Structure)
├── VisitLog (Singly Linked List)
├── PreApprovalList (Doubly Linked List)
├── ApprovalQueue (Queue)
├── PriorityApprovalQueue (Heap)
├── User Management (HashMap)
└── Sorting & Searching Algorithms
How to Run the Project

Future Enhancements

Integration with database systems

Web or mobile-based interface

Face recognition for visitor identification

Real-time notifications for tenants
